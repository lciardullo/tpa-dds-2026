package ar.edu.utn.frba.service.eventos;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;

@Service
public class NotificadorEstadosLogistica {
    private final NotificacionOutbox outbox;
    private final DonanteRepository donantes;
    private final String routingKey;
    private final String emailAdministracion;
    public NotificadorEstadosLogistica(NotificacionOutbox outbox, DonanteRepository donantes,
            @Value("${donnatrack.events.routing-keys.notificacion-logistica:notificacion.logistica}") String routingKey,
            @Value("${ADMIN_NOTIFICACIONES_EMAIL:}") String emailAdministracion) {
        this.outbox = outbox; this.donantes = donantes; this.routingKey = routingKey;
        this.emailAdministracion = emailAdministracion.trim();
    }
    public record Aviso(String idExterno, String nombre, MedioContacto medioContacto, String tipo, String detalle) {}
    public void registrar(DonacionSegmentada segmento, EstadoDonacionEvent evento) {
        String sufijo = Map.of("En Traslado", "RUTA_INICIADA", "Entregada", "ENTREGA_EXITOSA",
                "Entrega Fallida", "ENTREGA_FALLIDA").get(evento.estado());
        if (sufijo == null) return;
        var entidad = segmento.getEntidadBeneficiaria();
        if (entidad != null) {
            var medio = entidad.getMails().isEmpty() ? entidad.getTelefono() : entidad.getMails().getFirst();
            outbox.guardar(routingKey, new Aviso(entidad.getId().toString(), entidad.getRazonSocial(), medio,
                    "ENTIDAD_" + sufijo, evento.detalleNotificacion()));
        }
        var donante = donantes.findById(segmento.getIdDonante()).orElseThrow();
        outbox.guardar(routingKey, new Aviso(donante.getId().toString(), donante.getNombre(), donante.getMedioPreferido(),
                "DONANTE_" + sufijo, evento.detalleNotificacion()));
        if ("ENTREGA_FALLIDA".equals(sufijo)) {
            var medio = emailAdministracion.isEmpty() ? new MedioContacto(TipoMedio.PORTAL, "ADMIN")
                    : new MedioContacto(TipoMedio.EMAIL, emailAdministracion);
            outbox.guardar(routingKey, new Aviso("ADMIN", "Administración", medio, "ADMIN_ENTREGA_FALLIDA",
                    "Donación segmentada #" + segmento.getId() + ". " + evento.detalleNotificacion()));
        }
    }
}
