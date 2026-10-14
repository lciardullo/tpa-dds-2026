package ar.edu.utn.frba.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class IncentivosPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String perfilKey;
    private final String donacionKey;
    public IncentivosPublisher(RabbitTemplate rabbitTemplate,
            @Value("${donnatrack.events.exchange}") String exchange,
            @Value("${donnatrack.events.routing-keys.incentivos-perfil}") String perfilKey,
            @Value("${donnatrack.events.routing-keys.incentivos-donacion}") String donacionKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.perfilKey = perfilKey;
        this.donacionKey = donacionKey;
    }
    public void publicarPerfil(IncentivosEvent evento) { enviarConfirmado(perfilKey, evento); }
    public void publicarDonacion(IncentivosEvent evento) { enviarConfirmado(donacionKey, evento); }

    private void enviarConfirmado(String key, IncentivosEvent evento) {
        var correlation = new CorrelationData(evento.eventoId().toString());
        rabbitTemplate.convertAndSend(exchange, key, evento, message -> {
            message.getMessageProperties().setMessageId(evento.eventoId().toString());
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return message;
        }, correlation);
        try {
            var confirm = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirm.isAck() || correlation.getReturned() != null) {
                throw new IllegalStateException("RabbitMQ no confirmó una cola de destino para el evento");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Publicación interrumpida", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new IllegalStateException("No se recibió confirmación de RabbitMQ", e);
        }
    }
}
