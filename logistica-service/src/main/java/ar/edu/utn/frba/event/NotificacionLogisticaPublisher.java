package ar.edu.utn.frba.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NotificacionLogisticaPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public NotificacionLogisticaPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donnatrack.events.exchange}") String exchange,
            @Value("${donnatrack.events.routing-keys.notificacion-logistica}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicar(NotificacionLogisticaEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }
}
