package ar.edu.utn.frba.frontend.services;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.multipart.MultipartFile;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

/** El trabajo pertenece a la sesión administradora; cada petición procesa un lote acotado. */
@Service
@SessionScope
public class ImportacionCsvService implements ar.edu.utn.frba.observability.TraceParentSource {
    private volatile String traceParent;
    private long startedAt;
    private boolean completionRecorded;
    @Override public String observationTraceParent() { return traceParent; }
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ImportacionCsvService.class);
    private final CsvDonantesReader lector;
    private final DonantesApiService donantes;
    private final AuthDonantesApiService auth;
    private final SecureRandom random = new SecureRandom();
    private List<CsvDonantesReader.Fila> filas = List.of();
    private UUID trabajo;
    private int procesadas, creados, actualizados;
    private final List<ErrorFila> errores = new ArrayList<>();
    private final List<Credencial> credenciales = new ArrayList<>();
    private List<Pendiente> lote = List.of();
    private static final int TAMANO_LOTE = 500;
    private static class Pendiente {
        final CsvDonantesReader.Fila fila;
        final UUID solicitud = UUID.randomUUID();
        final String password;
        boolean validada, bienvenida;
        String error;
        DonantesApiService.ImportacionResultado perfil;
        Boolean cuentaNueva;
        Pendiente(CsvDonantesReader.Fila fila, String password) { this.fila = fila; this.password = password; this.error = fila.error(); }
    }
    private String pausa;
    private boolean descargadas;
    private Instant ultimoUso;

    public ImportacionCsvService(CsvDonantesReader lector, DonantesApiService donantes, AuthDonantesApiService auth) {
        this.lector = lector; this.donantes = donantes; this.auth = auth;
    }
    public record ErrorFila(int fila, String mensaje) {}
    private record Credencial(String email, String password) {
        @Override public String toString() { return "Credencial[protegida]"; }
    }
    public record Estado(UUID id, int total, int procesadas, int creados, int actualizados,
                         int cuentasCreadas, int fallidas, boolean finalizada, String pausa, List<ErrorFila> errores) {}

    public synchronized Estado iniciar(MultipartFile archivo) {
        caducar();
        if (trabajo != null && procesadas < filas.size()) throw new IllegalArgumentException("Ya hay una importación en curso. Continuá el trabajo actual.");
        if (!credenciales.isEmpty() && !descargadas) throw new IllegalArgumentException("Descargá las credenciales del trabajo anterior antes de iniciar otro.");
        var nuevas = lector.leer(archivo);
        traceParent = ar.edu.utn.frba.observability.TraceContext.capture();
        startedAt = System.nanoTime(); completionRecorded = false;
        filas = nuevas; trabajo = UUID.randomUUID(); procesadas = creados = actualizados = 0;
        log.info("Importación {} iniciada con {} filas", trabajo, filas.size());
        errores.clear(); credenciales.clear(); lote = List.of(); pausa = null; descargadas = false;
        return estado();
    }

    public synchronized Estado procesar(UUID id) {
        comprobar(id); pausa = null;
        if (procesadas == filas.size()) return estado();
        if (lote.isEmpty()) {
            lote = filas.subList(procesadas, Math.min(procesadas + TAMANO_LOTE, filas.size())).stream().map(f -> {
                byte[] secreto = new byte[18]; random.nextBytes(secreto);
                return new Pendiente(f, "Dt_" + Base64.getUrlEncoder().withoutPadding().encodeToString(secreto));
            }).toList();
        }
        long inicio = System.nanoTime();
        String etapa = "validacion";
        int cantidad = lote.size();
        try {
            ar.edu.utn.frba.observability.Telemetry.stage("import.validate_accounts", this::validarCuentas);
            long validacion = System.nanoTime(); etapa = "perfiles";
            ar.edu.utn.frba.observability.Telemetry.stage("import.save_profiles", this::guardarPerfiles);
            long perfiles = System.nanoTime(); etapa = "cuentas";
            ar.edu.utn.frba.observability.Telemetry.stage("import.save_accounts", this::guardarCuentas);
            long cuentas = System.nanoTime(); etapa = "bienvenidas";
            for (int i = 0; i < lote.size(); i++) {
                var p = lote.get(i);
                if (p.error == null && Boolean.TRUE.equals(p.cuentaNueva) && procesadas + i < 5 && !p.bienvenida) {
                    donantes.enviarBienvenida(p.fila.datos().email(), p.password); p.bienvenida = true;
                }
            }
            for (var p : lote) {
                if (p.error != null) errores.add(new ErrorFila(p.fila.numero(), p.error));
                else {
                    if (p.perfil.creado()) creados++; else actualizados++;
                    if (Boolean.TRUE.equals(p.cuentaNueva)) { credenciales.add(new Credencial(p.fila.datos().email(), p.password)); descargadas = false; }
                }
            }
            procesadas += lote.size(); lote = List.of();
            ar.edu.utn.frba.observability.Telemetry.count("donatrack.import.rows", "csv", "processed", cantidad);
            ar.edu.utn.frba.observability.Telemetry.duration("donatrack.import.batch.duration", "csv", "success", (System.nanoTime()-inicio)/1e9);
            if (procesadas == filas.size() && !completionRecorded) {
                completionRecorded = true;
                String outcome = errores.isEmpty() ? "success" : "partial";
                ar.edu.utn.frba.observability.Telemetry.duration("donatrack.import.duration", "csv", outcome, (System.nanoTime()-startedAt)/1e9);
                ar.edu.utn.frba.observability.Telemetry.count("donatrack.import.rows", "csv", "failed", errores.size());
                var registro = errores.isEmpty() ? log.atInfo() : log.atError();
                registro.log("Importación {} finalizada: {} filas procesadas, {} donantes creados, {} actualizados y {} filas con errores", trabajo, procesadas, creados, actualizados, errores.size());
            }
            log.debug("Importación {}: lote de {} filas confirmado, {} procesadas en total (validación {} ms, perfiles {} ms, cuentas {} ms, lote {} ms)",
                    trabajo, cantidad, procesadas, (validacion-inicio)/1_000_000, (perfiles-validacion)/1_000_000,
                    (cuentas-perfiles)/1_000_000, (System.nanoTime()-inicio)/1_000_000);
        } catch (RuntimeException e) {
            log.error("No se pudo completar el lote de la importación {}: {} filas, etapa {}, causa {}, después de {} ms. La importación quedó pausada", trabajo, cantidad, etapa,
                    e.getClass().getSimpleName(), (System.nanoTime()-inicio)/1_000_000);
            ar.edu.utn.frba.observability.Telemetry.duration("donatrack.import.batch.duration", etapa, "paused", (System.nanoTime()-inicio)/1e9);
            pausa = "No se pudo confirmar el lote completo. Reintentá para continuar con los mismos identificadores y credenciales, sin duplicar las cuentas.";
        }
        return estado();
    }

    private void validarCuentas() {
        var pendientes = lote.stream().filter(p -> p.error == null && !p.validada).toList();
        if (pendientes.isEmpty()) return;
        var rechazos = auth.validarImportacionLote(pendientes.stream().map(p -> p.fila.datos().email()).toList());
        if (rechazos == null) throw new IllegalStateException("Falta confirmar la validación.");
        for (var p : pendientes) { p.error = rechazos.get(p.fila.datos().email()); p.validada = true; }
    }

    private void guardarPerfiles() {
        var pendientes = lote.stream().filter(p -> p.error == null && p.perfil == null).toList();
        if (pendientes.isEmpty()) return;
        var resultados = donantes.importarLote(pendientes.stream().map(p -> p.fila.datos()).toList());
        Map<String, DonantesApiService.ImportacionLoteResultado> porEmail = new HashMap<>();
        if (resultados == null) throw new IllegalStateException("Falta confirmar los perfiles.");
        for (var r : resultados) if (r == null || r.email() == null || porEmail.put(r.email(), r) != null) throw new IllegalStateException("Respuesta de perfiles inválida.");
        if (porEmail.size() != pendientes.size() || pendientes.stream().anyMatch(p -> !porEmail.containsKey(p.fila.datos().email()))) throw new IllegalStateException("Respuesta de perfiles incompleta.");
        for (var p : pendientes) {
            var r = porEmail.get(p.fila.datos().email());
            if (r.error() == null && r.donanteId() == null) throw new IllegalStateException("Perfil sin identificador.");
        }
        for (var p : pendientes) { var r = porEmail.get(p.fila.datos().email()); p.error = r.error(); p.perfil = new DonantesApiService.ImportacionResultado(r.donanteId(), r.creado()); }
    }

    private void guardarCuentas() {
        var pendientes = lote.stream().filter(p -> p.error == null && p.cuentaNueva == null).toList();
        if (pendientes.isEmpty()) return;
        var resultados = auth.importarLote(pendientes.stream().map(p -> new AuthDonantesApiService.Solicitud(p.solicitud, p.fila.datos().nombre(), p.fila.datos().email(), p.password)).toList());
        Map<UUID, AuthDonantesApiService.ImportacionFilaResultado> porId = new HashMap<>();
        if (resultados == null) throw new IllegalStateException("Falta confirmar las cuentas.");
        for (var r : resultados) if (r == null || r.solicitudId() == null || porId.put(r.solicitudId(), r) != null) throw new IllegalStateException("Respuesta de cuentas inválida.");
        if (porId.size() != pendientes.size() || pendientes.stream().anyMatch(p -> !porId.containsKey(p.solicitud))) throw new IllegalStateException("Respuesta de cuentas incompleta.");
        for (var p : pendientes) { var r = porId.get(p.solicitud); p.error = r.error(); p.cuentaNueva = r.credencialesGeneradas(); }
    }

    public synchronized Estado estado() {
        caducar();
        if (trabajo == null) return null;
        ultimoUso = Instant.now();
        return new Estado(trabajo, filas.size(), procesadas, creados, actualizados, credenciales.size(), errores.size(),
                procesadas == filas.size(), pausa, List.copyOf(errores.subList(0, Math.min(100, errores.size()))));
    }

    public synchronized String credenciales(UUID id) {
        comprobar(id); descargadas = true;
        StringBuilder csv = new StringBuilder("\uFEFFEmail,Password\r\n");
        for (var c : credenciales) csv.append(celda(c.email())).append(',').append(celda(c.password())).append("\r\n");
        return csv.toString();
    }

    public synchronized String errores(UUID id) {
        comprobar(id);
        StringBuilder csv = new StringBuilder("\uFEFFFila,Error\r\n");
        for (var e : errores) csv.append(e.fila()).append(',').append(celda(e.mensaje())).append("\r\n");
        return csv.toString();
    }
    private String celda(String valor) {
        String segura = valor.matches("^[=+@\\-\\t\\r].*") ? "'" + valor : valor;
        return "\"" + segura.replace("\"", "\"\"") + "\"";
    }
    private void comprobar(UUID id) {
        caducar();
        if (trabajo == null || !trabajo.equals(id)) throw new IllegalArgumentException("No encontramos esa importación en esta sesión.");
        ultimoUso = Instant.now();
    }
    private void caducar() {
        if (ultimoUso != null && ultimoUso.plusSeconds(1800).isBefore(Instant.now())) {
            filas = List.of(); credenciales.clear(); errores.clear(); trabajo = null; lote = List.of(); traceParent = null;
        }
    }
}
