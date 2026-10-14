package ar.edu.utn.frba.event;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "evento_incentivos_procesado") @NoArgsConstructor
public class EventoIncentivosProcesado {
    @Id private UUID eventoId;
    @Column(nullable = false) private UUID donanteId;
    @Column(nullable = false) private Instant procesadoEn;
    public EventoIncentivosProcesado(UUID eventoId, UUID donanteId) {
        this.eventoId = eventoId; this.donanteId = donanteId; this.procesadoEn = Instant.now();
    }
}
