package ar.edu.utn.frba.listener;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificacionService.RecepcionNotificacionService;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import tools.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class NotificacionesListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NotificacionesListener.class);
    private final RecepcionNotificacionService recepcion;
    private final ObjectMapper mapper;
    private final RabbitTemplate rabbit;
    private final String exchange;
    public NotificacionesListener(RecepcionNotificacionService recepcion, ObjectMapper mapper, RabbitTemplate rabbit,
            @Value("${donnatrack.events.exchange}") String exchange) {
        this.recepcion = recepcion; this.mapper = mapper; this.rabbit = rabbit; this.exchange = exchange;
    }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Aviso(String idExterno, String nombre, MedioContacto medioContacto, String tipo, String detalle, Integer diasInactividad, String credencialesCifradas) {}

    @RabbitListener(queues = {"${donnatrack.events.queues.inactividad-prolongada}", "${donnatrack.events.queues.donacion-asignada}",
            "${donnatrack.events.queues.aviso-donante}", "${donnatrack.events.queues.mision-cumplida}",
            "${donnatrack.events.queues.cambio-categoria}", "${donnatrack.events.queues.notificacion-logistica}"},
            containerFactory = "notificacionesContainerFactory")
    public void recibir(Message mensaje) {
        NotificationCreateRequest request;
        try {
            var aviso = mapper.readValue(mensaje.getBody(), Aviso.class);
            var tipo = aviso.diasInactividad() != null ? TipoNotificacion.DONANTE_SIN_INTERACCION : TipoNotificacion.valueOf(aviso.tipo());
            var detalle = aviso.diasInactividad() != null ? "Pasaron " + aviso.diasInactividad() + " dias desde tu ultima interaccion." : aviso.detalle();
            request = new NotificationCreateRequest(aviso.idExterno(), aviso.nombre(), aviso.medioContacto(), tipo, detalle, aviso.credencialesCifradas());
            if (request.idExterno() == null || request.idExterno().isBlank() || request.medioContacto() == null
                    || request.medioContacto().getTipo() == null || request.medioContacto().getValor() == null
                    || request.medioContacto().getValor().isBlank()) throw new IllegalArgumentException("Aviso sin destinatario o medio de contacto");
        } catch (RuntimeException e) { trasladar(mensaje, "notificacion.error"); return; }
        try {
            recepcion.recibir(mensaje.getMessageProperties().getMessageId(), request);
            log.info("Aviso recibido y guardado para envio: operation=notification.received event_id={} notification_type={} channel={} outcome=success",
                    mensaje.getMessageProperties().getMessageId(), request.tipo(), request.medioContacto().getTipo());
        } catch (IllegalArgumentException e) { trasladar(mensaje, "notificacion.error"); }
        catch (RuntimeException e) {
            trasladar(mensaje, "notificacion.retry." + mensaje.getMessageProperties().getReceivedRoutingKey());
        }
    }

    private void trasladar(Message mensaje, String routingKey) {
        var confirmacion = new CorrelationData(UUID.randomUUID().toString());
        mensaje.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        rabbit.send(exchange, routingKey, mensaje, confirmacion);
        try {
            if (!confirmacion.getFuture().get(5, TimeUnit.SECONDS).isAck() || confirmacion.getReturned() != null)
                throw new IllegalStateException("No se confirmó la conservación de la notificación");
            log.warn("Aviso trasladado a cola de revision o reintento: operation=notification.requeued event_id={} routing_key={} outcome=retry",
                    mensaje.getMessageProperties().getMessageId(), routingKey);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("Publicación interrumpida", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new IllegalStateException("No se confirmó el traslado de la notificación", e);
        }
    }
}
