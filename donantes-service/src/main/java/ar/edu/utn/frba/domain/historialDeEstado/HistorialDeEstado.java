package ar.edu.utn.frba.domain.historialDeEstado;

import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_estado_donacion")
public class HistorialDeEstado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donacion_segmentada_id", nullable = false)
    private DonacionSegmentada donacionSegmentada;
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
    @Transient
    @Getter
    private EstadoDonacion estadoDonacion;
    @Column(name = "estado_donacion", nullable = false)
    private String estadoDonacionNombre;
    private String justificacion;

    protected HistorialDeEstado() {
    }

    public HistorialDeEstado(EstadoDonacion estadoDonacion, String justificacion) {
        this.fechaHora = LocalDateTime.now();
        this.estadoDonacion = estadoDonacion;
        this.estadoDonacionNombre = estadoDonacion.getNombre();
        this.justificacion = justificacion;
    }

    public HistorialDeEstado(EstadoDonacion estadoDonacion) {
        this.fechaHora = LocalDateTime.now();
        this.estadoDonacion = estadoDonacion;
        this.estadoDonacionNombre = estadoDonacion.getNombre();
        this.justificacion = null;
    }

    public void asociarADonacionSegmentada(DonacionSegmentada donacionSegmentada) {
        this.donacionSegmentada = donacionSegmentada;
    }

    @PrePersist
    @PreUpdate
    private void guardarNombreDeEstado() {
        this.estadoDonacionNombre = estadoDonacion.getNombre();
    }

    @PostLoad
    private void reconstruirEstado() {
        this.estadoDonacion = EstadoDonacion.desdeNombre(estadoDonacionNombre);
    }

}
