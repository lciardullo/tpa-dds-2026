package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.dtos.event.NotificacionLogisticaEvent;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class LogisticaListener {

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
        notificacionService.enviarNotificacion(notificacionService.crearNotificacion(request));
    }
}
