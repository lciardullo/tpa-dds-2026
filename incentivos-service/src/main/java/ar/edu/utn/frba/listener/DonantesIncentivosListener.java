package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.event.IncentivosEvent;
import ar.edu.utn.frba.service.eventos.IncentivosEventProcessor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonantesIncentivosListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DonantesIncentivosListener.class);
    private final IncentivosEventProcessor processor;
    public DonantesIncentivosListener(IncentivosEventProcessor processor) { this.processor = processor; }

    @RabbitListener(queues = "${donnatrack.events.queues.incentivos}")
    public void recibirEvento(IncentivosEvent evento) {
        processor.procesar(evento);
        log.info("Evento {} de tipo {} recibido de Donantes y procesado (donante {}, donación {})",
                evento.eventoId(), evento.tipo(), evento.donanteId(), evento.donacionId());
    }
}
