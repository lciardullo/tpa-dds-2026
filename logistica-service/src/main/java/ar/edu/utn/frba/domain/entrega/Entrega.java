package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity("entregas")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Entrega {
    @Id
    private Long id;
    private String idEntidadBeneficiaria;
    /** Identifica la donación original; se usa para consultar sus datos y notificar al donante. */
    private String idDonacion;
    /** Identifica el segmento de la donación; se usa para actualizar su estado en Donaciones. */
    private String idDonacionSegmentada;
    private Direccion direccion;
    private double pesoKg;
    private double volumenM3;
    private EstadoEntrega estado;
    private LocalDateTime fechaEntrega;
    private String motivoFallida;
    private boolean replanificable;

    public Entrega(Long id,
                   String idEntidadBeneficiaria,
                   String idDonacion,
                   Direccion direccion,
                   double pesoKg,
                   double volumenM3,
                   EstadoEntrega estado,
                   LocalDateTime fechaEntrega,
                   String motivoFallida,
                   boolean replanificable) {
        this(id, idEntidadBeneficiaria, idDonacion, null, direccion, pesoKg, volumenM3, estado,
                fechaEntrega, motivoFallida, replanificable);
    }

    public Entrega(Direccion direccion, double pesoKg, double volumenM3) {
        this.direccion = direccion;
        this.pesoKg = pesoKg;
        this.volumenM3 = volumenM3;
        this.estado = EstadoEntrega.PENDIENTE;
        this.replanificable = false;
    }

    public void marcarComoNoRecibida(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new BusinessException("El motivo de la entrega no recibida es obligatorio");
        }
        if (this.estado == EstadoEntrega.ENTREGADA) {
            throw new BusinessException("No se puede marcar como no recibida una entrega ya entregada");
        }

        this.estado = EstadoEntrega.NO_RECIBIDA;
        this.fechaEntrega = null;
        this.motivoFallida = motivo;
        this.replanificable = false;
    }

    public void volverAPendiente() {
        if (this.estado != EstadoEntrega.NO_RECIBIDA && this.estado != EstadoEntrega.REPLANIFICABLE) {
            throw new BusinessException("Solo una entrega no recibida o replanificable puede volver a pendiente");
        }

        this.estado = EstadoEntrega.PENDIENTE;
        this.fechaEntrega = null;
        this.motivoFallida = null;
        this.replanificable = false;
    }
}
