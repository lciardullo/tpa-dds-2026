package ar.edu.utn.frba.domain.entidad;

import java.util.Objects;

import jakarta.persistence.Index;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

@Setter
@Getter
@Entity
@Table(name = "necesidad", indexes = @Index(name = "idx_necesidad_renovacion", columnList = "tipo_necesidad,proxima_renovacion"))
public class Necesidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tipo_necesidad", nullable = false, length = 20)
    private String tipoNecesidad;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private SubCategoria subCategoria;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;
    private String descripcion;
    private Double cantRequerida;
    private Double cantRecibida;
    @Enumerated(EnumType.STRING)
    private Frecuencia frecuencia;
    private LocalDate inicioPeriodo;
    @Column(name = "proxima_renovacion")
    private LocalDate proximaRenovacion;
    private LocalDate fechaBaja;

    public boolean estaActiva() {
        return fechaBaja == null;
    }

    public void darDeBaja() {
        if (estaActiva()) fechaBaja = hoy();
    }

    public static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    protected Necesidad() {
    }

    public void asociarAEntidad(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public Necesidad(TipoNecesidad tipoNecesidad,
                        SubCategoria subCategoria,
                        String descripcion,
                        Double cantRequerida,
                        Frecuencia frecuencia) {

        this.tipoNecesidad = tipoNecesidad.name();
        this.subCategoria = subCategoria;
        this.descripcion = descripcion;
        this.cantRequerida = cantRequerida;
        this.cantRecibida = 0.0;
        this.frecuencia = frecuencia;
        validarDatos(descripcion, cantRequerida, frecuencia);
        renovarPeriodo(hoy());
    }

    public void actualizarDatos(SubCategoria subCategoria, String descripcion, Double cantidad, Frecuencia frecuencia) {
        validarDatos(descripcion, cantidad, frecuencia);
        if (this.frecuencia != frecuencia)
            throw new IllegalArgumentException("No se puede cambiar la frecuencia de una necesidad registrada");
        this.subCategoria = Objects.requireNonNull(subCategoria, "La subcategoría es obligatoria");
        this.descripcion = descripcion.trim();
        this.cantRequerida = cantidad;
    }

    private void validarDatos(String descripcion, Double cantidad, Frecuencia frecuencia) {
        if (descripcion == null || descripcion.isBlank())
            throw new IllegalArgumentException("La descripción de la necesidad es obligatoria");
        if (cantidad == null || !Double.isFinite(cantidad) || cantidad <= 0)
            throw new IllegalArgumentException("La cantidad requerida debe ser mayor a cero");
        if ((getTipoNecesidad() == TipoNecesidad.RECURRENTE) != (frecuencia != null))
            throw new IllegalArgumentException("La frecuencia es obligatoria solo para necesidades recurrentes");
    }

    public LocalDate periodoDe(LocalDate fecha) {
        if (frecuencia == null) return null;
        return switch (frecuencia) {
            case DIARIO -> fecha;
            case SEMANAL -> fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MENSUAL -> fecha.withDayOfMonth(1);
            case ANUAL -> fecha.withDayOfYear(1);
        };
    }

    public void renovarPeriodo(LocalDate fecha) {
        if (frecuencia == null) return;
        LocalDate periodo = periodoDe(fecha);
        if (inicioPeriodo != null && !periodo.isAfter(inicioPeriodo)) return;
        inicioPeriodo = periodo;
        proximaRenovacion = siguientePeriodo(periodo);
        cantRecibida = 0.0;
    }

    private LocalDate siguientePeriodo(LocalDate periodo) {
        return switch (frecuencia) {
            case DIARIO -> periodo.plusDays(1);
            case SEMANAL -> periodo.plusWeeks(1);
            case MENSUAL -> periodo.plusMonths(1);
            case ANUAL -> periodo.plusYears(1);
        };
    }

    public Double getCantRecibida() {
        if (frecuencia != null && !Objects.equals(inicioPeriodo, periodoDe(hoy()))) return 0.0;
        return cantRecibida == null ? 0.0 : cantRecibida;
    }

    public LocalDate getInicioPeriodo() {
        return frecuencia == null ? null : periodoDe(hoy());
    }

    public LocalDate getProximaRenovacion() {
        if (frecuencia == null) return null;
        return siguientePeriodo(getInicioPeriodo());
    }

    public double getCantPendiente() {
        return Math.max(0, cantRequerida - getCantRecibida());
    }

    public double getPorcentajeCubierto() {
        return Math.min(100, getCantRecibida() * 100 / cantRequerida);
    }

    public void ajustarRecepcion(double cantidad, LocalDate fechaEntrega, LocalDate fechaActual) {
        if (!Double.isFinite(cantidad)) throw new IllegalArgumentException("La cantidad recibida no es válida");
        renovarPeriodo(fechaActual);
        if (frecuencia == null || Objects.equals(inicioPeriodo, periodoDe(fechaEntrega)))
            cantRecibida = Math.max(0, (cantRecibida == null ? 0 : cantRecibida) + cantidad);
    }

    public void registrarCantRecibida(BienDonado bienDonado) {
        ajustarRecepcion(bienDonado.getCantidad().doubleValue(), hoy(), hoy());
    }

    public Boolean estaSatisfecha() {
        return getCantPendiente() == 0;
    }

    public void reiniciarCiclo() {
        if (getTipoNecesidad() != TipoNecesidad.RECURRENTE) {
            throw new IllegalStateException("Solo las necesidades recurrentes pueden reiniciar su ciclo");
        }
        this.cantRecibida = 0.0;
    }

    public TipoNecesidad getTipoNecesidad() {
        return TipoNecesidad.valueOf(tipoNecesidad);
    }
}
