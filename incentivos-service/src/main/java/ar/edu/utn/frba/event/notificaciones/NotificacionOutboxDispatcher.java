package ar.edu.utn.frba.event.notificaciones;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.slf4j.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "donnatrack.notificaciones-outbox.enabled", matchIfMissing = true)
public class NotificacionOutboxDispatcher {
    private static final Logger log = LoggerFactory.getLogger(NotificacionOutboxDispatcher.class);
    private final NotificacionOutboxRepository repository;
    private final RabbitTemplate rabbit;
    private final TransactionTemplate tx;
    private final String exchange;
    public NotificacionOutboxDispatcher(NotificacionOutboxRepository repository, RabbitTemplate rabbit,
            PlatformTransactionManager manager, @Value("${donnatrack.events.exchange}") String exchange) {
        this.repository = repository; this.rabbit = rabbit; this.tx = new TransactionTemplate(manager); this.exchange = exchange;
    }
    @Scheduled(fixedDelayString = "${donnatrack.notificaciones-outbox.interval-ms:1000}")
    public void despachar() {
        for (int i = 0; i < 25; i++) {
            Boolean procesado = tx.execute(status -> {
                var pendientes = repository.pendientes(Instant.now(), PageRequest.of(0, 1));
                if (pendientes.isEmpty()) return false;
                var e = pendientes.getFirst();
                try (var observationScope = ar.edu.utn.frba.observability.TraceContext.restore(e.getTraceParent())) {
                    var props = new MessageProperties();
                    props.setMessageId(e.getId()); props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                    props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    var confirmacion = new CorrelationData(e.getId());
                    rabbit.send(exchange, e.getRoutingKey(), new Message(e.getPayload().getBytes(StandardCharsets.UTF_8), props), confirmacion);
                    if (!confirmacion.getFuture().get(5, TimeUnit.SECONDS).isAck() || confirmacion.getReturned() != null)
                        throw new IllegalStateException("Publicación sin cola de destino confirmada");
                    e.setEnviado(true); e.setUltimoError(null);
                    ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "notificaciones", "success", 1);
                    log.info("Aviso publicado para Notificaciones: operation=outbox.publish target_service=notificaciones-service routing_key={} event_id={} outcome=success attempts={}", e.getRoutingKey(), e.getId(), e.getIntentos());
                } catch (Exception error) {
                    if (error instanceof InterruptedException) Thread.currentThread().interrupt();
                    e.setIntentos(e.getIntentos() + 1);
                    e.setProximoIntento(Instant.now().plusSeconds(Math.min(300, 2L << Math.min(e.getIntentos(), 7))));
                    e.setUltimoError(error.getClass().getSimpleName());
                    ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "notificaciones", "retry", 1);
                    log.warn("No se confirmo el aviso para Notificaciones: operation=outbox.publish target_service=notificaciones-service routing_key={} event_id={} outcome=retry attempts={} error_type={}", e.getRoutingKey(), e.getId(), e.getIntentos(), error.getClass().getSimpleName());
                }
                return true;
            });
            if (!Boolean.TRUE.equals(procesado)) return;
        }
    }
}
