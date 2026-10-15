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

/** Una transacción por fila: el perfil y su evento de incentivos se confirman juntos. */
@Service
public class ImportacionDonanteService {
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

    // Serializa las importaciones concurrentes dentro de esta instancia, incluyendo el commit.
    public synchronized Resultado importar(Fila fila) {
        Fila f = validar(fila);
        return transacciones.execute(status -> guardar(f));
    }

    private Resultado guardar(Fila f) {
        TipoDonante tipo = "HUMANA".equals(f.tipoPersona()) ? TipoDonante.PERSONA : TipoDonante.JURIDICA;
        var encontrados = donantes.findByEmail(f.email());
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
            personas.findByNumeroDocumento(DonantePersona.normalizarDni(f.documento())).stream()
                    .filter(p -> !p.getDonante().getId().equals(donante.getId()))
                    .findAny().ifPresent(p -> { throw new IllegalArgumentException("Ya existe un donante con ese DNI."); });
            String[] nombre = f.nombre().split("\\s+", 2);
            DonantePersona persona = nuevo ? new DonantePersona(nombre[0], nombre.length > 1 ? nombre[1] : "", null, f.documento(), null)
                    : personas.findByDonanteId(donante.getId()).orElseThrow(() -> new IllegalArgumentException("El perfil humano está incompleto."));
            persona.setNombre(nombre[0]); persona.setApellido(nombre.length > 1 ? nombre[1] : "");
            persona.setNumeroDocumento(f.documento()); persona.setDonante(donante);
            actualizarTelefono(donante, f.telefono());
            personas.save(persona);
        } else {
            DonantePersonaJuridica persona = nuevo ? new DonantePersonaJuridica(null, f.nombre())
                    : juridicas.findByDonanteId(donante.getId()).orElseThrow(() -> new IllegalArgumentException("El perfil jurídico está incompleto."));
            persona.setRazonSocial(f.nombre()); persona.setNumeroDocumento(f.documento()); persona.setDonante(donante);
            actualizarTelefono(donante, f.telefono());
            juridicas.save(persona);
        }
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
