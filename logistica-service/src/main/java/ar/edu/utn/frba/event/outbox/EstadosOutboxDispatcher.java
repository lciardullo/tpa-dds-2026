package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.event.EstadoDonacionPublisher;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnProperty(name = "donnatrack.estados-outbox.enabled", matchIfMissing = true)
public class EstadosOutboxDispatcher {
    private static final Logger log = LoggerFactory.getLogger(EstadosOutboxDispatcher.class);
    private final EstadosOutboxStore store;
    private final EstadoDonacionPublisher publisher;
    public EstadosOutboxDispatcher(EstadosOutboxStore store, EstadoDonacionPublisher publisher) {
        this.store = store; this.publisher = publisher;
    }
    @Scheduled(fixedDelayString = "${donnatrack.estados-outbox.interval-ms:1000}")
    public synchronized void despachar() {
        for (int i = 0; i < 25; i++) {
            var pendiente = store.tomar();
            if (pendiente == null) return;
            try (var observationScope = ar.edu.utn.frba.observability.TraceContext.restore(pendiente.traceParent())) {
                publisher.publicar(pendiente.evento()); store.confirmar(pendiente);
                ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "estados", "success", 1);
                log.info("Estado logistico publicado para Donantes: operation=outbox.publish target_service=donantes-service event_id={} donacion_segmentada_id={} estado={} outcome=success",
                        pendiente.evento().eventoId(), pendiente.evento().segmentoId(), pendiente.evento().estado());
            }
            catch (RuntimeException e) {
                store.reintentar(pendiente, e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
                ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "estados", "retry", 1);
                log.warn("No se confirmo el estado para Donantes: operation=outbox.publish target_service=donantes-service event_id={} outcome=retry attempts={} error_type={}", pendiente.evento().eventoId(), pendiente.intentos() + 1, e.getClass().getSimpleName());
            }
        }
    }
}
