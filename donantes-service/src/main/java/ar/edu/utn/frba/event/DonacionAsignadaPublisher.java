package ar.edu.utn.frba.event;

import ar.edu.utn.frba.event.dto.DonanteDonacionAsignadaEvent;
import ar.edu.utn.frba.event.dto.EntidadDonacionAsignadaEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyDonacionAsignada;
    private final String routingKeyAvisoDonante;

    public DonacionAsignadaPublisher(RabbitTemplate rabbitTemplate,
                                     @Value("${donnatrack.events.exchange}") String exchange,
                                     @Value("${donnatrack.events.routing-keys.donacion-asignada}") String routingKeyDonacionAsignada,
                                     @Value("${donnatrack.events.routing-keys.aviso-donante}") String routingKeyAvisoDonante) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyDonacionAsignada = routingKeyDonacionAsignada;
        this.routingKeyAvisoDonante = routingKeyAvisoDonante;
    }

    public void publicarAsignacionAEntidad(EntidadDonacionAsignadaEvent evento) {
        rabbitTemplate.convertAndSend(exchange, routingKeyDonacionAsignada, evento);
    }

    public void publicarAvisoADonante(DonanteDonacionAsignadaEvent evento) {
        rabbitTemplate.convertAndSend(exchange, routingKeyAvisoDonante, evento);
    }
}
