package ar.edu.utn.frba.event;

import ar.edu.utn.frba.event.dto.DonanteInactivoEvent;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonanteInactivoPublisher {

    private final NotificacionOutbox outbox;
    private final String exchange;
    private final String routingKey;

    public DonanteInactivoPublisher(NotificacionOutbox outbox,
                                    @Value("${donnatrack.events.exchange}") String exchange,
                                    @Value("${donnatrack.events.routing-keys.inactividad-prolongada}") String routingKey) {
        this.outbox = outbox;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicarDonanteInactivo(DonanteInactivoEvent evento) {
        outbox.guardar(routingKey, evento);
    }
}
