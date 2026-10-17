package ar.edu.utn.frba.schedulers;

import ar.edu.utn.frba.event.outbox.IncentivosOutboxRepository;
import ar.edu.utn.frba.event.outbox.IncentivosOutboxDispatcher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class IncentivosOutboxScheduler {
    private final IncentivosOutboxRepository repository;
    private final IncentivosOutboxDispatcher dispatcher;
    public IncentivosOutboxScheduler(IncentivosOutboxRepository repository, IncentivosOutboxDispatcher dispatcher) {
        this.repository = repository; this.dispatcher = dispatcher;
    }
    @Scheduled(fixedDelayString = "${donnatrack.events.outbox.interval-ms:3000}")
    public void enviarPendientes() {
        repository.findTop50ByEnviadoFalseAndProximoIntentoLessThanEqualOrderByIdAsc(Instant.now())
                .forEach(entry -> dispatcher.despachar(entry.getId()));
    }
}
