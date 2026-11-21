package ar.edu.utn.frba.event.notificaciones;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notificaciones_outbox", indexes = @Index(name = "idx_notificaciones_outbox_pendiente", columnList = "enviado,proximoIntento"))
@Getter @Setter @NoArgsConstructor
public class NotificacionOutboxEntry {
    @Id private String id;
    @Column(nullable = false) private String routingKey;
    @Lob @Column(nullable = false, columnDefinition = "LONGTEXT") private String payload;
    @Column(length = 128) private String traceParent;
    private Instant creadoEn = Instant.now();
    private boolean enviado;
    private int intentos;
    private Instant proximoIntento;
    private String ultimoError;
    public NotificacionOutboxEntry(String routingKey, String payload) {
        this.traceParent = ar.edu.utn.frba.observability.TraceContext.capture();
        this.id = UUID.randomUUID().toString();
        this.routingKey = routingKey; this.payload = payload; this.proximoIntento = Instant.now();
    }
}
