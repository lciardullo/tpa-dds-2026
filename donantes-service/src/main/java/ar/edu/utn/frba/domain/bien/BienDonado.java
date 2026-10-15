package ar.edu.utn.frba.domain.bien;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@Entity
@Table(name = "bien_donado")
public class BienDonado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String descripcion;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal cantidad;
    @Column(precision = 19, scale = 4)
    private BigDecimal pesoKg;
    @Column(precision = 19, scale = 4)
    private BigDecimal volumenM3;
    private String fotoUrl;
    public void actualizarFoto(String fotoUrl) { this.fotoUrl = fotoUrl; }
    private LocalDate fechaVencimiento;
    @Enumerated(EnumType.STRING)
    private Estado estadoArticulo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnidadMedida unidad;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private SubCategoria subCategoria;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donacion_id", nullable = false)
    private Donacion donacion;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donacion_segmentada_id")
    private DonacionSegmentada donacionSegmentada;

    protected BienDonado() {
    }

    public BienDonado(String descripcion, BigDecimal cantidad, String fotoUrl, LocalDate fechaVencimiento, Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria) {
        this(descripcion, cantidad, fotoUrl, fechaVencimiento, estadoArticulo, unidad, subCategoria, null, null);
    }

    public BienDonado(String descripcion, BigDecimal cantidad, String fotoUrl, LocalDate fechaVencimiento,
                      Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria,
                      BigDecimal pesoKg, BigDecimal volumenM3) {
        this.descripcion = descripcion;
        if (cantidad == null || cantidad.signum() <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        this.cantidad = cantidad;
        this.pesoKg = pesoKg;
        this.volumenM3 = volumenM3;
        this.fotoUrl = fotoUrl;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoArticulo = estadoArticulo;
        this.unidad = Objects.requireNonNull(unidad, "La unidad de medida es obligatoria");
        this.subCategoria = Objects.requireNonNull(subCategoria, "La subcategoria es obligatoria");
        validarSegunCategoria();
    }

    public BienDonado(String descripcion, Double cantidad, String fotoUrl, LocalDate fechaVencimiento, Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria) {
        this(descripcion, BigDecimal.valueOf(cantidad), fotoUrl, fechaVencimiento, estadoArticulo, unidad, subCategoria);
    }

    private void validarSegunCategoria() {
        if (subCategoria.requiereEstado() && estadoArticulo == null)
            throw new IllegalArgumentException("La categoria requiere indicar el estado del articulo");
        if (subCategoria.requiereFechaVencimiento() && fechaVencimiento == null)
            throw new IllegalArgumentException("La categoria requiere indicar la fecha de vencimiento");
    }

    public void asignarDonacion(Donacion donacion) {
        this.donacion = donacion;
    }

    public void asignarDonacionSegmentada(DonacionSegmentada donacionSegmentada) {
        this.donacionSegmentada = donacionSegmentada;
    }

    public BienDonado conCantidad(BigDecimal nuevaCantidad) {
        return new BienDonado(descripcion, nuevaCantidad, fotoUrl, fechaVencimiento,
                estadoArticulo, unidad, subCategoria, pesoKg, volumenM3);
    }

    public BienDonado combinarCon(BienDonado otro) {
        return new BienDonado(descripcion, cantidad.add(otro.cantidad), fotoUrl, fechaVencimiento,
                estadoArticulo, unidad, subCategoria,
                sumarSiAmbosExisten(pesoKg, otro.pesoKg),
                sumarSiAmbosExisten(volumenM3, otro.volumenM3));
    }

    private BigDecimal sumarSiAmbosExisten(BigDecimal primero, BigDecimal segundo) {
        return primero == null || segundo == null ? null : primero.add(segundo);
    }
}
