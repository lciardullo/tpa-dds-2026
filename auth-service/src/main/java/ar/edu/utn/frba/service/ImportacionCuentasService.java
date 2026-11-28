package ar.edu.utn.frba.service;

import ar.edu.utn.frba.controller.AltaDonanteController.Solicitud;
import ar.edu.utn.frba.entities.*;
import ar.edu.utn.frba.repository.*;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Agrupa consultas y commits; el trabajo de BCrypt conserva su costo y tiene concurrencia acotada. */
@Service
public class ImportacionCuentasService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ImportacionCuentasService.class);
    private final UsuariosRepository usuarios;
    private final RolesRepository roles;
    private final TransactionTemplate transacciones;
    private final ExecutorService hashes;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ImportacionCuentasService(UsuariosRepository usuarios, RolesRepository roles, PlatformTransactionManager tx,
            @Value("${importacion.hash-workers:8}") int workers) {
        this.usuarios = usuarios; this.roles = roles; this.transacciones = new TransactionTemplate(tx);
        this.hashes = Executors.newFixedThreadPool(Math.max(1, Math.min(workers, 16)));
    }
    public record Resultado(UUID solicitudId, boolean credencialesGeneradas, String error) {}

    public Map<String, String> validar(List<String> emails) {
        comprobarTamano(emails);
        Map<String, String> errores = new HashMap<>();
        for (var u : usuarios.buscarParaImportacion(emails.stream().map(this::normalizar).toList())) {
            if (!esDonante(u)) errores.put(normalizar(u.getNombreDeUsuario()), "La cuenta no es exclusivamente donante.");
        }
        return errores;
    }

    public synchronized List<Resultado> importar(List<Solicitud> solicitudes) {
        long inicio = System.nanoTime();
        comprobarTamano(solicitudes);
        Set<String> emails = new HashSet<>(); Set<UUID> ids = new HashSet<>();
        for (var s : solicitudes) {
            if (s == null || s.solicitudId() == null || s.nombre() == null || s.nombre().isBlank()
                    || s.password() == null || s.password().length() < 12 || s.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                    || !emails.add(normalizar(s.username())) || !ids.add(s.solicitudId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lote de cuentas inválido.");
        }
        Map<String, Usuario> existentes = usuarios.buscarParaImportacion(emails).stream()
                .collect(Collectors.toMap(u -> normalizar(u.getNombreDeUsuario()), Function.identity()));
        Map<UUID, CompletableFuture<String>> pendientes = new HashMap<>();
        Map<UUID, CompletableFuture<Boolean>> recuperaciones = new HashMap<>();
        for (var s : solicitudes) {
            var existente = existentes.get(normalizar(s.username()));
            if (existente == null) pendientes.put(s.solicitudId(), CompletableFuture.supplyAsync(() -> encoder.encode(s.password()), hashes));
            else if (esDonante(existente) && s.solicitudId().equals(existente.getSolicitudAltaId())) {
                String hashActual = existente.getContrasenia();
                recuperaciones.put(s.solicitudId(), CompletableFuture.supplyAsync(() -> encoder.matches(s.password(), hashActual), hashes));
            }
        }
        // No se mantiene una transacción ni una conexión SQL mientras se calculan los hashes.
        Map<UUID, String> calculados = new HashMap<>();
        pendientes.forEach((id, futuro) -> calculados.put(id, futuro.join()));
        Map<UUID, Boolean> recuperadas = new HashMap<>();
        recuperaciones.forEach((id, futuro) -> recuperadas.put(id, futuro.join()));
        long finHashes = System.nanoTime();
        List<Resultado> respuesta = transacciones.execute(status -> {
            Rol rol = roles.findByNombre("DONANTE").orElseGet(() -> { var r = new Rol(); r.setNombre("DONANTE"); return roles.save(r); });
            List<Usuario> nuevas = new ArrayList<>(); List<Resultado> resultado = new ArrayList<>();
            for (var s : solicitudes) {
                Usuario u = existentes.get(normalizar(s.username()));
                if (u != null) {
                    boolean recuperada = Boolean.TRUE.equals(recuperadas.get(s.solicitudId()));
                    resultado.add(new Resultado(s.solicitudId(), recuperada, esDonante(u) ? null : "La cuenta no es exclusivamente donante."));
                    continue;
                }
                u = new Usuario(); u.setNombre(s.nombre().trim()); u.setNombreDeUsuario(normalizar(s.username()));
                u.setContrasenia(calculados.get(s.solicitudId())); u.setSolicitudAltaId(s.solicitudId());
                u.getSolicitudesAltaRol().put("DONANTE", s.solicitudId()); u.agregarRol(rol); nuevas.add(u);
                resultado.add(new Resultado(s.solicitudId(), true, null));
            }
            usuarios.saveAll(nuevas); usuarios.flush();
            return resultado;
        });
        log.debug("Importación de cuentas: {} filas procesadas y {} contraseñas nuevas preparadas (preparación {} ms, guardado {} ms, total {} ms)",
                solicitudes.size(), calculados.size(), (finHashes-inicio)/1_000_000,
                (System.nanoTime()-finHashes)/1_000_000, (System.nanoTime()-inicio)/1_000_000);
        return respuesta;
    }

    private boolean esDonante(Usuario u) { return u.getRoles().size() == 1 && "DONANTE".equals(u.getRoles().getFirst().getNombre()); }
    private void comprobarTamano(List<?> lote) {
        if (lote == null || lote.isEmpty() || lote.size() > 500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El lote debe contener entre 1 y 500 filas.");
    }
    private String normalizar(String email) {
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email inválido.");
        return email.trim().toLowerCase(Locale.ROOT);
    }
    @PreDestroy public void cerrar() { hashes.shutdown(); }
}
