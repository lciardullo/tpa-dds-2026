package ar.edu.utn.frba.event;

import ar.edu.utn.frba.event.dto.DonanteDonacionAsignadaEvent;
import ar.edu.utn.frba.event.dto.EntidadDonacionAsignadaEvent;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaPublisher {

    private final NotificacionOutbox outbox;
    private final String exchange;
    private final String routingKeyDonacionAsignada;
    private final String routingKeyAvisoDonante;

    public DonacionAsignadaPublisher(NotificacionOutbox outbox,
                                     @Value("${donnatrack.events.exchange}") String exchange,
                                     @Value("${donnatrack.events.routing-keys.donacion-asignada}") String routingKeyDonacionAsignada,
                                     @Value("${donnatrack.events.routing-keys.aviso-donante}") String routingKeyAvisoDonante) {
        this.outbox = outbox;
        this.exchange = exchange;
        this.routingKeyDonacionAsignada = routingKeyDonacionAsignada;
        this.routingKeyAvisoDonante = routingKeyAvisoDonante;
    }

    public void publicarAsignacionAEntidad(EntidadDonacionAsignadaEvent evento) {
        outbox.guardar(routingKeyDonacionAsignada, evento);
    }

    public void publicarAvisoADonante(DonanteDonacionAsignadaEvent evento) {
        outbox.guardar(routingKeyAvisoDonante, evento);
    }
}
