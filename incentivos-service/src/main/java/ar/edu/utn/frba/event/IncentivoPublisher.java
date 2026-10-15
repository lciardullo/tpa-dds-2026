package ar.edu.utn.frba.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IncentivoPublisher {
    

    private final NotificacionOutbox outbox;
    private final String exchange;
    private final String routingKeyMisionCumplida;
    private final String routingKeyCambioCategoria;

    public IncentivoPublisher(
            NotificacionOutbox outbox,
            @Value("${donnatrack.events.exchange}") String exchange,
            @Value("${donnatrack.events.routing-keys.mision-cumplida}") String routingKeyMisionCumplida,
            @Value("${donnatrack.events.routing-keys.cambio-categoria}") String routingKeyCambioCategoria
    ) {
        this.outbox = outbox;
        this.exchange = exchange;
        this.routingKeyMisionCumplida = routingKeyMisionCumplida;
        this.routingKeyCambioCategoria = routingKeyCambioCategoria;
    }

    public void publicarMisionCumplida(DonanteIncentivoEvent event) {
        outbox.guardar(routingKeyMisionCumplida, event);
    }

    public void publicarCambioCategoria(DonanteIncentivoEvent event) {
        outbox.guardar(routingKeyCambioCategoria, event);
    }
}