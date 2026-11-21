package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.event.IncentivosEvent;
import ar.edu.utn.frba.event.IncentivosPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;

@Service
public class IncentivosOutboxDispatcher {
    private static final Logger log = LoggerFactory.getLogger(IncentivosOutboxDispatcher.class);
    private final IncentivosOutboxRepository repository;
    private final IncentivosPublisher publisher;
    private final ObjectMapper mapper;
    public IncentivosOutboxDispatcher(IncentivosOutboxRepository repository, IncentivosPublisher publisher, ObjectMapper mapper) {
        this.repository = repository; this.publisher = publisher; this.mapper = mapper;
    }
    @Transactional
    public void despachar(Long id) {
        repository.buscarParaEnviar(id).ifPresent(entry -> {
            if (entry.isEnviado() || entry.getProximoIntento().isAfter(Instant.now())) return;
            try (var observationScope = ar.edu.utn.frba.observability.TraceContext.restore(entry.getTraceParent())) {
                var evento = mapper.readValue(entry.getPayload(), IncentivosEvent.class);
                if ("PERFIL".equals(entry.getTipo())) publisher.publicarPerfil(evento);
                else publisher.publicarDonacion(evento);
                entry.setEnviado(true);
                entry.setEnviadoEn(Instant.now());
                entry.setUltimoError(null);
                ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "incentivos", "success", 1);
                log.info("Evento publicado para Incentivos: operation=outbox.publish target_service=incentivos-service event_type={} event_id={} donante_id={} donacion_id={} outcome=success attempts={}",
                        entry.getTipo(), entry.getEventoId(), evento.donanteId(), evento.donacionId(), entry.getIntentos());
            } catch (RuntimeException e) {
                entry.setIntentos(entry.getIntentos() + 1);
                entry.setProximoIntento(Instant.now().plusSeconds(Math.min(300, 3L << Math.min(entry.getIntentos(), 6))));
                String error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                entry.setUltimoError(error.substring(0, Math.min(error.length(), 500)));
                ar.edu.utn.frba.observability.Telemetry.count("donatrack.outbox.deliveries", "incentivos", "retry", 1);
                log.warn("No se confirmo el evento para Incentivos: operation=outbox.publish target_service=incentivos-service event_id={} outcome=retry attempts={} error_type={}", entry.getEventoId(), entry.getIntentos(), e.getClass().getSimpleName());
            }
            repository.save(entry);
        });
    }
}
