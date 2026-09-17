package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dtos.event.DonanteDonacionAsignadaEvent;
import ar.edu.utn.frba.dtos.event.DonanteInactivoEvent;
import ar.edu.utn.frba.dtos.event.EntidadDonacionAsignadaEvent;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificacionEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEventListener.class);

    private final NotificacionService notificacionService;

    public NotificacionEventListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @RabbitListener(queues = "${donnatrack.events.queues.inactividad-prolongada}")
    public void onDonanteInactivoEvent(DonanteInactivoEvent evento) {
        NotificationCreateRequest request = new NotificationCreateRequest(
                evento.idExterno(),
                evento.nombre(),
                evento.medioContacto(),
                TipoNotificacion.DONANTE_SIN_INTERACCION,
                "Pasaron " + evento.diasInactividad() + " dias desde tu ultima interaccion."
        );
        procesarNotificacion(request);
    }

    @RabbitListener(queues = "${donnatrack.events.queues.donacion-asignada}")
    public void onEntidadDonacionAsignadaEvent(EntidadDonacionAsignadaEvent evento) {
        NotificationCreateRequest request = new NotificationCreateRequest(
                evento.idExterno(),
                evento.nombre(),
                evento.medioContacto(),
                TipoNotificacion.valueOf(evento.tipo()),
                evento.detalle()
        );
        procesarNotificacion(request);
    }

    @RabbitListener(queues = "${donnatrack.events.queues.aviso-donante}")
    public void onDonanteDonacionAsignadaEvent(DonanteDonacionAsignadaEvent evento) {
        NotificationCreateRequest request = new NotificationCreateRequest(
                evento.idExterno(),
                evento.nombre(),
                evento.medioContacto(),
                TipoNotificacion.valueOf(evento.tipo()),
                evento.detalle()
        );
        procesarNotificacion(request);
    }

    private void procesarNotificacion(NotificationCreateRequest request) {
        Notificacion notificacion = notificacionService.crearNotificacion(request);
        try {
            notificacionService.enviarNotificacion(notificacion);
        } catch (Exception e) {
            // No relanzar: el mensaje ya genero una notificacion y RabbitMQ lo confirmara.
            log.warn("Notificacion {} creada pero no se pudo enviar: {}", notificacion.getId(), e.getMessage());
        }
    }
}
