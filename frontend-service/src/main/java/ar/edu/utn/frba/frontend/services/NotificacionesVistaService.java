package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DestinatarioDTO;
import ar.edu.utn.frba.frontend.dto.NotificacionDTO;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

// Notificaciones de un donante o una entidad. notificaciones-service las guarda por "destinatario", y cada
// destinatario tiene un idExterno que es el id del donante / la entidad en su servicio de origen.
@Service
public class NotificacionesVistaService {

    private static final ZoneId ZONA = ZoneId.systemDefault();
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotificacionesApiService api;

    public NotificacionesVistaService(NotificacionesApiService api) {
        this.api = api;
    }

    public record NotifFila(String id, String mensaje, String tiempo, boolean noLeida) {
    }

    // Más recientes primero. Lista vacía si el usuario no tiene destinatario o el servicio no responde.
    public List<NotifFila> deUsuario(String idExterno) {
        return notificaciones(idExterno).stream()
                .sorted(Comparator.comparing((NotificacionDTO n) -> instante(n.fechaCreacion()),
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(n -> new NotifFila(n.id(), n.mensaje(), tiempo(instante(n.fechaCreacion())),
                        !Boolean.TRUE.equals(n.leida())))
                .toList();
    }

    public int sinLeer(String idExterno) {
        return (int) notificaciones(idExterno).stream().filter(n -> !Boolean.TRUE.equals(n.leida())).count();
    }

    // Marca una por una (notificaciones-service no tiene "marcar todas").
    public void marcarTodasComoLeidas(String idExterno) {
        for (NotificacionDTO n : notificaciones(idExterno)) {
            if (!Boolean.TRUE.equals(n.leida())) {
                api.marcarComoLeida(n.id());
            }
        }
    }

    private List<NotificacionDTO> notificaciones(String idExterno) {
        if (idExterno == null) return List.of();
        return Intento.de("notificaciones", () -> api.obtenerDestinatarios().stream()
                        .filter(d -> idExterno.equals(d.idExterno()))
                        .map(DestinatarioDTO::id)
                        .findFirst()
                        .map(api::obtenerPorDestinatario)
                        .orElse(List.of()),
                List.<NotificacionDTO>of());
    }

    // java.util.Date llega como texto ISO ("2026-10-04T21:00:00.000+00:00") o como millis, según la configuración.
    private Instant instante(Object fecha) {
        try {
            if (fecha instanceof Number n) return Instant.ofEpochMilli(n.longValue());
            if (fecha instanceof String s && !s.isBlank()) {
                try {
                    return OffsetDateTime.parse(s).toInstant();
                } catch (RuntimeException e) {
                    return LocalDateTime.parse(s).atZone(ZONA).toInstant();
                }
            }
        } catch (RuntimeException e) {
            // formato desconocido: se muestra sin fecha
        }
        return null;
    }

    private String tiempo(Instant instante) {
        if (instante == null) return "";
        Duration pasado = Duration.between(instante, Instant.now());
        long minutos = Math.max(0, pasado.toMinutes());
        var fecha = instante.atZone(ZONA);
        if (minutos < 60) return "Hace " + minutos + " min";
        if (fecha.toLocalDate().equals(java.time.LocalDate.now(ZONA))) return "Hoy, " + fecha.format(HORA);
        long dias = java.time.temporal.ChronoUnit.DAYS.between(fecha.toLocalDate(), java.time.LocalDate.now(ZONA));
        if (dias == 1) return "Ayer";
        if (dias < 7) return "Hace " + dias + " días";
        return fecha.format(FECHA);
    }
}
