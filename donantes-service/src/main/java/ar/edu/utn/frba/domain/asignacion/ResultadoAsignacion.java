package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Entity
@Table(name = "resultado_asignacion")
public class ResultadoAsignacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donacion_segmentada_id", nullable = false)
    private DonacionSegmentada donacionSegmentada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entidad_beneficiaria_id", nullable = false)
    private EntidadBeneficiaria entidad;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal puntuacion;

    protected ResultadoAsignacion() {
    }

    public ResultadoAsignacion(EntidadBeneficiaria entidad, BigDecimal puntuacion) {
        this.entidad= entidad;
        this.puntuacion= puntuacion;
    }

    public void asociarADonacionSegmentada(DonacionSegmentada donacionSegmentada) {
        this.donacionSegmentada = donacionSegmentada;
    }
}
