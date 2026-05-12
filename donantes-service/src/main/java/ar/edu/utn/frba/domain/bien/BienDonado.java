package ar.edu.utn.frba.domain.bien;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BienDonado {
    private String descripcion;
    @Getter
    private BigDecimal cantidad;
    private String fotoUrl;
    @Getter
    private LocalDate fechaVencimiento;
    @Getter
    private Estado estadoArticulo;
    @Getter
    private UnidadMedida unidad;
    @Getter
    private SubCategoria subCategoria;

    public BienDonado(String descripcion, BigDecimal cantidad, String fotoUrl, LocalDate fechaVencimiento, Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.fotoUrl = fotoUrl;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoArticulo = estadoArticulo;
        this.unidad = unidad;
        this.subCategoria = subCategoria;
    }

    public BienDonado(String descripcion, Double cantidad, String fotoUrl, LocalDate fechaVencimiento, Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria) {
        this(descripcion, BigDecimal.valueOf(cantidad), fotoUrl, fechaVencimiento, estadoArticulo, unidad, subCategoria);
    }

    public Boolean esPerecedero() {
        return this.subCategoria.getEsPerecedero();
    }
}
