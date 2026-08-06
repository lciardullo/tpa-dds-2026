package ar.edu.utn.frba.domain.bien;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
public class BienDonado {
    private String descripcion;
    private BigDecimal cantidad;
    private String fotoUrl;
    private LocalDate fechaVencimiento;
    private Estado estadoArticulo;
    private UnidadMedida unidad;
    private SubCategoria subCategoria;

    public BienDonado(String descripcion, BigDecimal cantidad, String fotoUrl, LocalDate fechaVencimiento, Estado estadoArticulo, UnidadMedida unidad, SubCategoria subCategoria) {
        this.descripcion = descripcion;
        if (cantidad == null || cantidad.signum() <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        this.cantidad = cantidad;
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

    public BienDonado conCantidad(BigDecimal nuevaCantidad) {
        return new BienDonado(descripcion, nuevaCantidad, fotoUrl, fechaVencimiento,
                estadoArticulo, unidad, subCategoria);
    }
}
