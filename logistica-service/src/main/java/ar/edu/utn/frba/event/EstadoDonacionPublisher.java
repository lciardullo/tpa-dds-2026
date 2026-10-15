package ar.edu.utn.frba.event;

import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class EstadoDonacionPublisher {
    private final RabbitTemplate rabbit;
    private final String exchange;
    public EstadoDonacionPublisher(RabbitTemplate rabbit, @Value("${donnatrack.events.exchange}") String exchange) {
        this.rabbit = rabbit; this.exchange = exchange;
    }
    public void publicar(EstadoDonacionEvent evento) {
        var confirmacion = new CorrelationData(evento.eventoId());
        rabbit.convertAndSend(exchange, "logistica.estado", evento, mensaje -> {
            mensaje.getMessageProperties().setMessageId(evento.eventoId());
            mensaje.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return mensaje;
        }, confirmacion);
        try {
            if (!confirmacion.getFuture().get(5, TimeUnit.SECONDS).isAck() || confirmacion.getReturned() != null)
                throw new IllegalStateException("RabbitMQ no confirmó una cola de destino");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("Publicación interrumpida", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new IllegalStateException("No se confirmó la publicación del estado", e);
        }
    }
}
