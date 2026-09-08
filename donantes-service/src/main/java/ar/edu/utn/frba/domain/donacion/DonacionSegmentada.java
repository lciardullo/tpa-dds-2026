package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.domain.historialDeEstado.HistorialDeEstado;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "donacion_segmentada")
public class DonacionSegmentada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donacion_id", nullable = false)
    private Donacion donacion;
    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_donado_id", nullable = false)
    private BienDonado bienDonado;
    @OneToMany(mappedBy = "donacionSegmentada", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaHora ASC")
    private List<HistorialDeEstado> historialDeEstados;
    private Date fechaAsignacion;
    @OneToMany(mappedBy = "donacionSegmentada", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ResultadoAsignacion> listaCandidatos = new ArrayList<>();

    @Column(name = "ranking_generado", nullable = false)
    private boolean rankingGenerado;
    @Transient
    private EstadoDonacion estadoActual;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;

    protected DonacionSegmentada() {
        this.historialDeEstados = new ArrayList<>();
    }

    public DonacionSegmentada(BienDonado bienInicial, Donacion donacion) {
        this.historialDeEstados = new ArrayList<>();
        this.bienDonado = Objects.requireNonNull(bienInicial, "El bien donado es obligatorio");
        this.donacion = Objects.requireNonNull(donacion, "La donacion es obligatoria");
        this.fechaAsignacion = null;
        this.listaCandidatos = new ArrayList<>();
        this.rankingGenerado = false;
        this.estadoActual= null;
        this.transicionarA(new EnDeposito(), null);

    }

    public Long getIdDonacion() {
        return donacion.getId();
    }

    public java.util.UUID getIdDonante() {
        return donacion.getIdDonante();
    }

    public void transicionarA(EstadoDonacion nuevoEstado, String justificacion) {
        if (this.estadoActual != null) {
            this.estadoActual.validarTransicion(nuevoEstado);
        }

        this.setEstadoActual(nuevoEstado);
        HistorialDeEstado nuevoRegistro = new HistorialDeEstado(nuevoEstado, justificacion);
        nuevoRegistro.asociarADonacionSegmentada(this);
        this.historialDeEstados.add(nuevoRegistro);
    }


    public EstadoDonacion getEstadoActual() {
        if (this.historialDeEstados.isEmpty()) {
            return null;
        }
        return this.historialDeEstados.getLast().getEstadoDonacion();
   }

    public void asociarAEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public void setListaCandidatos(List<ResultadoAsignacion> candidatos) {
        this.listaCandidatos.clear();
        if (candidatos != null) {
            candidatos.forEach(candidato -> {
                candidato.asociarADonacionSegmentada(this);
                this.listaCandidatos.add(candidato);
            });
        }
        this.rankingGenerado = true;
    }

    /*public void asignar() {
        this.getEstadoActual().asignar(this);
    }

    public void planificarRuta() {
        this.getEstadoActual().planificarRuta(this);
    }

    public void ponerEnTraslado() {
        this.getEstadoActual().ponerEnTraslado(this);
    }

    public void marcarEntregada() {
        this.getEstadoActual().marcarEntregada(this);
    }

    public void fallarEntrega(String justificacion) {
        this.getEstadoActual().fallarEntrega(this, justificacion);
    }

    public void marcarVencida() {
        this.getEstadoActual().marcarVencida(this);
    }*/
}
