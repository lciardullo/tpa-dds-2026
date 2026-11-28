package ar.edu.utn.frba.domain.donacion;

import java.time.LocalDate;

import ar.edu.utn.frba.domain.entidad.Necesidad;

import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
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
import java.math.BigDecimal;
import java.util.Collection;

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
    @OneToMany(mappedBy = "donacionSegmentada", fetch = FetchType.LAZY)
    @org.hibernate.annotations.BatchSize(size = 100)
    private List<BienDonado> bienesDonados = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private SubCategoria subCategoria;
    @Column(name = "cantidad_total", nullable = false, precision = 19, scale = 4)
    private BigDecimal cantidadTotal;
    @Column(name = "peso_kg_total", precision = 19, scale = 4)
    private BigDecimal pesoKgTotal;
    @Column(name = "volumen_m3_total", precision = 19, scale = 4)
    private BigDecimal volumenM3Total;
    @OneToMany(mappedBy = "donacionSegmentada", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaHora ASC, id ASC")
    @org.hibernate.annotations.BatchSize(size = 100)
    private List<HistorialDeEstado> historialDeEstados;
    private Date fechaAsignacion;
    @OneToMany(mappedBy = "donacionSegmentada", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ResultadoAsignacion> listaCandidatos = new ArrayList<>();

    @Column(name = "ranking_generado", nullable = false)
    private boolean rankingGenerado;
    private Long ultimaVersionLogistica;
    private String ultimoEventoLogisticaId;
    @Transient
    private EstadoDonacion estadoActual;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "necesidad_id")
    private Necesidad necesidad;
    private Double cantidadImputada;
    private Boolean entregaIncentivada;
    private LocalDate fechaRecepcionImputada;

    protected DonacionSegmentada() {
        this.historialDeEstados = new ArrayList<>();
    }

    public DonacionSegmentada(Collection<BienDonado> bienesIniciales, Donacion donacion) {
        this.historialDeEstados = new ArrayList<>();
        if (bienesIniciales == null || bienesIniciales.isEmpty()) {
            throw new IllegalArgumentException("La donacion segmentada debe contener al menos un bien");
        }
        this.donacion = java.util.Objects.requireNonNull(donacion, "La donacion es obligatoria");
        this.fechaAsignacion = null;
        this.listaCandidatos = new ArrayList<>();
        this.rankingGenerado = false;
        this.estadoActual= null;
        bienesIniciales.forEach(this::agregarBienDonado);
        recalcularTotales();
        this.transicionarA(new EnDeposito(), null);

    }

    public void agregarBienDonado(BienDonado bienDonado) {
        java.util.Objects.requireNonNull(bienDonado, "El bien donado es obligatorio");
        if (subCategoria == null) {
            subCategoria = bienDonado.getSubCategoria();
        } else if (!subCategoria.equals(bienDonado.getSubCategoria())) {
            throw new IllegalArgumentException("Todos los bienes de una segmentada deben pertenecer a la misma subcategoria");
        }
        bienDonado.asignarDonacionSegmentada(this);
        this.bienesDonados.add(bienDonado);
        recalcularTotales();
    }

    public BienDonado getBienRepresentativo() {
        return bienesDonados.getFirst();
    }

    public void validarNoVencida() {
        if (bienesDonados.stream().anyMatch(b -> b.getFechaVencimiento() != null
                && b.getFechaVencimiento().isBefore(LocalDate.now()))) {
            throw new ar.edu.utn.frba.exceptions.BusinessException("La donación está vencida y no puede asignarse.");
        }
    }

    public void marcarComoVencida() {
        var actual = getEstadoActual();
        if (actual instanceof ar.edu.utn.frba.domain.estadoDonaciones.Vencida) return;
        if (!(actual instanceof EnDeposito) || entidadBeneficiaria != null)
            throw new ar.edu.utn.frba.exceptions.BusinessException("Solo se puede marcar vencida una donación en depósito y sin entidad asignada.");
        if (bienesDonados.stream().noneMatch(b -> b.getFechaVencimiento() != null
                && b.getFechaVencimiento().isBefore(LocalDate.now())))
            throw new ar.edu.utn.frba.exceptions.BusinessException("La donación todavía no venció o no tiene fecha de vencimiento.");
        transicionarA(new ar.edu.utn.frba.domain.estadoDonaciones.Vencida(), "Vencimiento registrado por el administrador");
    }

    public BigDecimal getCantidadTotal() {
        return cantidadTotal;
    }

    public BigDecimal getPesoKgTotal() {
        return pesoKgTotal;
    }

    public BigDecimal getVolumenM3Total() {
        return volumenM3Total;
    }

    private void recalcularTotales() {
        cantidadTotal = bienesDonados.stream()
                .map(BienDonado::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        pesoKgTotal = totalOpcional(BienDonado::getPesoKg);
        volumenM3Total = totalOpcional(BienDonado::getVolumenM3);
    }

    private BigDecimal totalOpcional(java.util.function.Function<BienDonado, BigDecimal> valor) {
        List<BigDecimal> valores = bienesDonados.stream().map(valor).toList();
        return valores.stream().anyMatch(java.util.Objects::isNull)
                ? null
                : valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getIdDonacion() {
        return donacion.getId();
    }

    public java.util.UUID getIdDonante() {
        return donacion.getIdDonante();
    }

    public void transicionarA(EstadoDonacion nuevoEstado, String justificacion) {
        // El campo temporal estadoActual no se reconstruye al cargar desde la base.
        EstadoDonacion estadoVigente = getEstadoActual();
        if (estadoVigente != null) {
            estadoVigente.validarTransicion(nuevoEstado);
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

    public void liberarAsignacionEnDeposito() {
        if (!(getEstadoActual() instanceof EnDeposito)) {
            throw new ar.edu.utn.frba.exceptions.BusinessException("Solo se puede liberar la asignación de una donación en depósito.");
        }
        this.entidadBeneficiaria = null;
        this.necesidad = null;
        this.fechaAsignacion = null;
        this.listaCandidatos.clear();
        this.rankingGenerado = false;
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
