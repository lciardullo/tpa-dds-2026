package ar.edu.utn.frba.domain.entrega;

import dev.morphia.annotations.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity(useDiscriminator = false)
@Getter @Setter @NoArgsConstructor
public class CambioEstadoDonacion {
    private String traceParent;
    private String eventoId;
    private Long segmentoId;
    private long version;
    private String estado;
    private Instant ocurridoEn;
    private String detalleNotificacion;

    public CambioEstadoDonacion(Long segmentoId, String estado) {
        this.eventoId = UUID.randomUUID().toString();
        this.segmentoId = segmentoId;
        this.estado = estado;
        this.ocurridoEn = Instant.now();
    }
}
