package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.donante.*;
import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.repositories.donante.Interface.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.util.Locale;
import java.util.UUID;
import java.util.*;

/** Una transacción por fila: el perfil y su evento de incentivos se confirman juntos. */
@Service
public class ImportacionDonanteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ImportacionDonanteService.class);
    private final DonanteRepository donantes;
    private final DonantePersonaRepository personas;
    private final DonantePersonaJuridicaRepository juridicas;
    private final IncentivosAdapter incentivos;
    private final TransactionTemplate transacciones;

    public ImportacionDonanteService(DonanteRepository donantes, DonantePersonaRepository personas,
            DonantePersonaJuridicaRepository juridicas, IncentivosAdapter incentivos,
            PlatformTransactionManager transacciones) {
        this.donantes = donantes; this.personas = personas; this.juridicas = juridicas;
        this.incentivos = incentivos; this.transacciones = new TransactionTemplate(transacciones);
    }

    public record Fila(String tipoPersona, String tipoDoc, String documento, String nombre, String email, String telefono) {}
    public record Resultado(UUID donanteId, boolean creado) {}
    public record ResultadoFila(String email, UUID donanteId, boolean creado, String error) {}

    private static class DatosLote {
        final Map<String, List<Donante>> emails = new HashMap<>();
        final Map<String, List<DonantePersona>> documentos = new HashMap<>();
        final Map<UUID, DonantePersona> humanas = new HashMap<>();
        final Map<UUID, DonantePersonaJuridica> juridicas = new HashMap<>();
    }

    private DatosLote cargar(List<Fila> filas) {
        var datos = new DatosLote();
        Set<String> emails = new HashSet<>(); Set<String> documentos = new HashSet<>();
        for (var f : filas) { emails.add(f.email()); if ("HUMANA".equals(f.tipoPersona())) documentos.add(DonantePersona.normalizarDni(f.documento())); }
        var existentes = donantes.findByEmails(emails);
        for (var d : existentes) for (var m : d.getMediosContacto()) {
            if (m.getTipo() == TipoMedio.EMAIL && emails.contains(m.getValor().toLowerCase(Locale.ROOT)))
                datos.emails.computeIfAbsent(m.getValor().toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(d);
        }
        if (!documentos.isEmpty()) for (var p : personas.findByDocumentos(documentos)) datos.documentos.computeIfAbsent(p.getNumeroDocumento(), k -> new ArrayList<>()).add(p);
        var ids = existentes.stream().map(Donante::getId).toList();
        if (!ids.isEmpty()) {
            for (var p : personas.findByDonanteIds(ids)) datos.humanas.put(p.getDonante().getId(), p);
            for (var p : juridicas.findByDonanteIds(ids)) datos.juridicas.put(p.getDonante().getId(), p);
        }
        return datos;
    }

    /** Camino normal: un commit por lote. Si hay datos inválidos, aísla el rechazo por fila. */
    public synchronized List<ResultadoFila> importarLote(List<Fila> filas) {
        if (filas == null || filas.isEmpty() || filas.size() > 500) throw new IllegalArgumentException("El lote debe contener entre 1 y 500 filas.");
        try {
            var limpias = filas.stream().map(this::validar).toList();
            var resultado = transacciones.execute(status -> {
                var datos = cargar(limpias);
                return limpias.stream().map(f -> { var r = guardar(f, datos); return new ResultadoFila(f.email(), r.donanteId(), r.creado(), null); }).toList();
            });
            for (var fila : resultado) logImportado(fila.donanteId(), fila.creado());
            return resultado;
        } catch (IllegalArgumentException | org.springframework.dao.DataIntegrityViolationException e) {
            List<ResultadoFila> resultado = new ArrayList<>();
            for (var fila : filas) {
                try { var r = importar(fila); resultado.add(new ResultadoFila(fila.email(), r.donanteId(), r.creado(), null)); }
                catch (IllegalArgumentException | org.springframework.dao.DataIntegrityViolationException invalida) {
                    resultado.add(new ResultadoFila(fila == null ? null : fila.email(), null, false, "Datos inválidos, duplicados o incompatibles con el perfil existente."));
                }
            }
            return resultado;
        }
    }

    // Serializa las importaciones concurrentes dentro de esta instancia, incluyendo el commit.
    public synchronized Resultado importar(Fila fila) {
        Fila f = validar(fila);
        var resultado = transacciones.execute(status -> guardar(f));
        logImportado(resultado.donanteId(), resultado.creado());
        return resultado;
    }

    private void logImportado(UUID donanteId, boolean creado) {
        log.info("Donante {} mediante importacion: event={} donante_id={} outcome=success",
                creado ? "creado" : "actualizado", creado ? "donor.created" : "donor.updated", donanteId);
    }

    private Resultado guardar(Fila f) {
        return guardar(f, null);
    }

    private Resultado guardar(Fila f, DatosLote datos) {
        TipoDonante tipo = "HUMANA".equals(f.tipoPersona()) ? TipoDonante.PERSONA : TipoDonante.JURIDICA;
        var encontrados = datos == null ? donantes.findByEmail(f.email()) : datos.emails.getOrDefault(f.email(), List.of());
        if (encontrados.size() > 1) throw new IllegalArgumentException("Hay varios perfiles con ese email; corregilos antes de importar.");
        boolean nuevo = encontrados.isEmpty();
        Donante donante = nuevo ? new Donante(f.nombre(), new MedioContacto(TipoMedio.EMAIL, f.email()), tipo) : encontrados.getFirst();
        if (donante.getTipoDonante() != tipo) throw new IllegalArgumentException("El email pertenece a otro tipo de persona.");
        donante.setNombre(f.nombre());
        // El portal vincula la cuenta con el email de contacto del perfil.
        var email = donante.getMediosContacto().stream()
                .filter(m -> m.getTipo() == TipoMedio.EMAIL && f.email().equalsIgnoreCase(m.getValor())).findFirst().orElseThrow();
        email.setValor(f.email());
        donante.elegirMedioPreferido(email);
        if (tipo == TipoDonante.PERSONA) {
            String dni = DonantePersona.normalizarDni(f.documento());
            var coincidencias = datos == null ? personas.findByNumeroDocumento(dni) : datos.documentos.getOrDefault(dni, List.of());
            coincidencias.stream().filter(p -> dni.equals(p.getNumeroDocumento()))
                    .filter(p -> !p.getDonante().getId().equals(donante.getId()))
                    .findAny().ifPresent(p -> { throw new IllegalArgumentException("Ya existe un donante con ese DNI."); });
            String[] nombre = f.nombre().split("\\s+", 2);
            DonantePersona persona = nuevo ? new DonantePersona(nombre[0], nombre.length > 1 ? nombre[1] : "", null, f.documento(), null)
                    : (datos == null ? personas.findByDonanteId(donante.getId()) : Optional.ofNullable(datos.humanas.get(donante.getId())))
                        .orElseThrow(() -> new IllegalArgumentException("El perfil humano está incompleto."));
            persona.setNombre(nombre[0]); persona.setApellido(nombre.length > 1 ? nombre[1] : "");
            persona.setNumeroDocumento(f.documento()); persona.setDonante(donante);
            actualizarTelefono(donante, f.telefono());
            personas.save(persona);
            if (datos != null) { datos.humanas.put(donante.getId(), persona); datos.documentos.computeIfAbsent(dni, k -> new ArrayList<>()).add(persona); }
        } else {
            DonantePersonaJuridica persona = nuevo ? new DonantePersonaJuridica(null, f.nombre())
                    : (datos == null ? juridicas.findByDonanteId(donante.getId()) : Optional.ofNullable(datos.juridicas.get(donante.getId())))
                        .orElseThrow(() -> new IllegalArgumentException("El perfil jurídico está incompleto."));
            persona.setRazonSocial(f.nombre()); persona.setNumeroDocumento(f.documento()); persona.setDonante(donante);
            actualizarTelefono(donante, f.telefono());
            juridicas.save(persona);
            if (datos != null) datos.juridicas.put(donante.getId(), persona);
        }
        if (datos != null && nuevo) datos.emails.put(f.email(), new ArrayList<>(List.of(donante)));
        incentivos.sincronizarDonante(donante.getId(), donante.getNombre(),
                tipo == TipoDonante.PERSONA ? "PERSONA_HUMANA" : "PERSONA_JURIDICA", donante.getMedioPreferido());
        return new Resultado(donante.getId(), nuevo);
    }

    private void actualizarTelefono(Donante donante, String telefono) {
        if (telefono.isBlank()) return;
        var medio = donante.getMediosContacto().stream().filter(m -> m.getTipo() == TipoMedio.TELEFONO).findFirst().orElse(null);
        if (medio == null) donante.agregarMedioContacto(new MedioContacto(TipoMedio.TELEFONO, telefono));
        else medio.setValor(telefono);
    }

    private Fila validar(Fila f) {
        if (f == null || f.tipoPersona() == null || f.tipoDoc() == null || f.documento() == null || f.nombre() == null || f.email() == null)
            throw new IllegalArgumentException("Faltan columnas obligatorias.");
        Fila limpia = new Fila(f.tipoPersona().trim().toUpperCase(Locale.ROOT), f.tipoDoc().trim().toUpperCase(Locale.ROOT),
                f.documento().trim(), f.nombre().trim(), f.email().trim().toLowerCase(Locale.ROOT), f.telefono() == null ? "" : f.telefono().trim());
        if (!("HUMANA".equals(limpia.tipoPersona()) && "DNI".equals(limpia.tipoDoc()))
                && !("JURIDICA".equals(limpia.tipoPersona()) && "CUIT".equals(limpia.tipoDoc())))
            throw new IllegalArgumentException("Usá HUMANA/DNI o JURIDICA/CUIT.");
        if (limpia.documento().isBlank() || limpia.nombre().isBlank() || !limpia.email().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Documento, nombre y email válido son obligatorios.");
        if (limpia.nombre().length() > 255 || limpia.email().length() > 255 || limpia.documento().length() > 255 || limpia.telefono().length() > 255)
            throw new IllegalArgumentException("Una columna supera los 255 caracteres.");
        return limpia;
    }
}
