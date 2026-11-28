package ar.edu.utn.frba.domain.planificacion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity("solicitudes_planificacion")
@Getter
@NoArgsConstructor
public class SolicitudPlanificacionPendiente {

    @Id
    private String requestId;
    private String traceParent;
    private String estado;
    private LocalDateTime creadaEn;
    private LocalDateTime actualizadaEn;

    public SolicitudPlanificacionPendiente(String requestId) {
        this(requestId, null);
    }

    public SolicitudPlanificacionPendiente(String requestId, String traceParent) {
        this.traceParent = traceParent;
        this.requestId = requestId;
        this.estado = "PENDIENTE";
        this.creadaEn = LocalDateTime.now();
        this.actualizadaEn = this.creadaEn;
    }
}
