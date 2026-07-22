package ar.edu.utn.frba.event;

import ar.edu.utn.frba.event.dto.DonanteInactivoEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonanteInactivoPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public DonanteInactivoPublisher(RabbitTemplate rabbitTemplate, 
                                    @Value("${donnatrack.events.exchange}") String exchange,
                                    @Value("${donnatrack.events.routing-keys.inactividad-prolongada}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicarDonanteInactivo(DonanteInactivoEvent evento) {
        rabbitTemplate.convertAndSend(exchange, routingKey, evento);
    }
}
