package ar.edu.utn.frba.frontend.services;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

/** El trabajo pertenece a la sesión administradora; cada petición procesa un lote acotado. */
@Service
@SessionScope
public class ImportacionCsvService {
    private final CsvDonantesReader lector;
    private final DonantesApiService donantes;
    private final AuthDonantesApiService auth;
    private final SecureRandom random = new SecureRandom();
    private List<CsvDonantesReader.Fila> filas = List.of();
    private UUID trabajo;
    private int procesadas, creados, actualizados;
    private final List<ErrorFila> errores = new ArrayList<>();
    private final List<Credencial> credenciales = new ArrayList<>();
    private UUID solicitud;
    private String password;
    private DonantesApiService.ImportacionResultado perfil;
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
        filas = nuevas; trabajo = UUID.randomUUID(); procesadas = creados = actualizados = 0;
        errores.clear(); credenciales.clear(); solicitud = null; password = null; perfil = null; pausa = null; descargadas = false;
        return estado();
    }

    public synchronized Estado procesar(UUID id) {
        comprobar(id); pausa = null;
        int limite = Math.min(procesadas + 25, filas.size());
        while (procesadas < limite) {
            var fila = filas.get(procesadas);
            if (fila.error() != null) { errores.add(new ErrorFila(fila.numero(), fila.error())); avanzar(); continue; }
            try {
                var datos = fila.datos();
                auth.validarImportacion(datos.email());
                if (solicitud == null) {
                    solicitud = UUID.randomUUID();
                    byte[] secreto = new byte[18]; random.nextBytes(secreto);
                    password = "Dt_" + Base64.getUrlEncoder().withoutPadding().encodeToString(secreto);
                }
                if (perfil == null) perfil = donantes.importarDonante(datos);
                boolean nuevaCuenta = auth.importar(solicitud, datos.nombre(), datos.email(), password);
                if (nuevaCuenta && procesadas < 5) {
                    try { donantes.enviarBienvenida(datos.email(), password); }
                    catch (RuntimeException e) {
                        pausa = "La cuenta está creada y su bienvenida está pendiente. Reintentá para completar el envío con las mismas credenciales.";
                        break;
                    }
                }
                if (nuevaCuenta) { credenciales.add(new Credencial(datos.email(), password)); descargadas = false; }
                if (perfil.creado()) creados++; else actualizados++;
                avanzar();
            } catch (WebClientResponseException e) {
                if (e.getStatusCode().value() == 400 || e.getStatusCode().value() == 409) {
                    errores.add(new ErrorFila(fila.numero(), perfil == null
                            ? "Datos rechazados o email incompatible con el perfil o la cuenta existentes."
                            : "Perfil guardado; la cuenta fue rechazada. Revisá Auth antes de reimportar."));
                    avanzar();
                } else { pausar(); break; }
            } catch (RuntimeException e) { pausar(); break; }
        }
        return estado();
    }

    private void pausar() {
        pausa = perfil == null ? "No se pudo confirmar la fila actual. Reintentá para continuar sin duplicarla."
                : "El perfil está guardado y su cuenta está pendiente. Reintentá para continuar con las mismas credenciales.";
    }
    private void avanzar() { procesadas++; solicitud = null; password = null; perfil = null; }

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
            filas = List.of(); credenciales.clear(); errores.clear(); trabajo = null; solicitud = null; password = null; perfil = null;
        }
    }
}
