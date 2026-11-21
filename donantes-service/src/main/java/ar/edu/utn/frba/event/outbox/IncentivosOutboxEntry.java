package ar.edu.utn.frba.event.outbox;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incentivos_outbox", indexes = @Index(name = "idx_incentivos_outbox_pendiente", columnList = "enviado,proximo_intento,id"))
@Getter @Setter @NoArgsConstructor
public class IncentivosOutboxEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private UUID eventoId;
    @Column(nullable = false)
    private String tipo;
    @Lob @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String payload;
    @Column(length = 128)
    private String traceParent;
    private Instant creadoEn = Instant.now();
    private boolean enviado;
    private int intentos;
    @Column(name = "proximo_intento", nullable = false)
    private Instant proximoIntento;
    private Instant enviadoEn;
    @Column(length = 500)
    private String ultimoError;

    public IncentivosOutboxEntry(String tipo) {
        this.traceParent = ar.edu.utn.frba.observability.TraceContext.capture();
        this.eventoId = UUID.randomUUID();
        this.tipo = tipo;
        this.payload = "{}";
        this.proximoIntento = Instant.now();
    }
}
