package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.dtos.event.NotificacionLogisticaEvent;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogisticaListener {

    private static final Logger log = LoggerFactory.getLogger(LogisticaListener.class);

    private final NotificacionService notificacionService;

    public LogisticaListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @RabbitListener(queues = "${donnatrack.events.queues.notificacion-logistica}")
    public void onNotificacionLogistica(NotificacionLogisticaEvent event) {
        NotificationCreateRequest request = new NotificationCreateRequest(
                event.idExterno(),
                event.nombre(),
                event.medioContacto(),
                TipoNotificacion.valueOf(event.tipo()),
                event.detalle()
        );
        Notificacion notificacion = notificacionService.crearNotificacion(request);
        try {
            notificacionService.enviarNotificacion(notificacion);
        } catch (Exception e) {
            // No relanzar: el mensaje ya genero una notificacion y RabbitMQ lo confirmara.
            log.warn("Notificacion {} creada pero no se pudo enviar: {}", notificacion.getId(), e.getMessage());
        }
    }
}
