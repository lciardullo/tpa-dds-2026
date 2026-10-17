package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.event.IncentivosEvent;
import ar.edu.utn.frba.service.eventos.IncentivosEventProcessor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonantesIncentivosListener {
    private final IncentivosEventProcessor processor;
    public DonantesIncentivosListener(IncentivosEventProcessor processor) { this.processor = processor; }

    @RabbitListener(queues = "${donnatrack.events.queues.incentivos}")
    public void recibirEvento(IncentivosEvent evento) {
        processor.procesar(evento);
    }
}
