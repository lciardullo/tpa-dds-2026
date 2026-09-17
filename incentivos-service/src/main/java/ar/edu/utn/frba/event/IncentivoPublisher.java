package ar.edu.utn.frba.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IncentivoPublisher {
    

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyMisionCumplida;
    private final String routingKeyCambioCategoria;

    public IncentivoPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donnatrack.events.exchange}") String exchange,
            @Value("${donnatrack.events.routing-keys.mision-cumplida}") String routingKeyMisionCumplida,
            @Value("${donnatrack.events.routing-keys.cambio-categoria}") String routingKeyCambioCategoria
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyMisionCumplida = routingKeyMisionCumplida;
        this.routingKeyCambioCategoria = routingKeyCambioCategoria;
    }

    public void publicarMisionCumplida(DonanteIncentivoEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKeyMisionCumplida, event);
    }

    public void publicarCambioCategoria(DonanteIncentivoEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKeyCambioCategoria, event);
    }
}