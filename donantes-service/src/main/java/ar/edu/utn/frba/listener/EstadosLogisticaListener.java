package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.service.eventos.EstadoLogisticaProcessor;
import ar.edu.utn.frba.config.EstadosLogisticaRabbitConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class EstadosLogisticaListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EstadosLogisticaListener.class);
    private final EstadoLogisticaProcessor processor;
    private final ObjectMapper mapper;
    private final RabbitTemplate rabbit;
    private final String exchange;
    public EstadosLogisticaListener(EstadoLogisticaProcessor processor, ObjectMapper mapper, RabbitTemplate rabbit,
            @Value("${donnatrack.events.exchange}") String exchange) {
        this.processor = processor; this.mapper = mapper; this.rabbit = rabbit; this.exchange = exchange;
    }

    @RabbitListener(queues = EstadosLogisticaRabbitConfig.COLA, concurrency = "1", containerFactory = "estadosLogisticaContainerFactory")
    public void recibir(Message mensaje) {
        EstadoDonacionEvent evento;
        try { evento = mapper.readValue(mensaje.getBody(), EstadoDonacionEvent.class); }
        catch (RuntimeException e) { apartar(mensaje); return; }
        try {
            processor.procesar(evento);
            log.info("Estado recibido de Logistica y procesado: operation=donation.state.received source_service=logistica-service event_id={} donacion_segmentada_id={} estado={} outcome=success",
                    evento.eventoId(), evento.segmentoId(), evento.estado());
        }
        catch (IllegalArgumentException e) { apartar(mensaje); }
        // Cualquier otro fallo provoca rechazo y pasa por la cola con demora antes de reintentar.
    }

    private void apartar(Message mensaje) {
        var confirmacion = new CorrelationData(UUID.randomUUID().toString());
        mensaje.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        rabbit.send(exchange, "logistica.estado.error", mensaje, confirmacion);
        try {
            if (!confirmacion.getFuture().get(5, TimeUnit.SECONDS).isAck() || confirmacion.getReturned() != null)
                throw new IllegalStateException("No se pudo conservar el mensaje inválido en la cola de errores");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("Publicación interrumpida", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new IllegalStateException("No se confirmó la cola de errores", e);
        }
    }
}
