package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DonacionSegmentada {

    private String descripcion;
    private BigDecimal cantidad;
    private LocalDate fechaVencimiento;
    private Estado estadoArticulo;
    private int cantidadEntera;
    private UnidadMedida unidad;
    private SubCategoria subCategoria;

    public DonacionSegmentada(String descripcion, BigDecimal cantidad, LocalDate fechaVencimiento, Estado estadoArticulo, int cantidadEntera, UnidadMedida unidad, SubCategoria subCategoria) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoArticulo = estadoArticulo;
        this.cantidadEntera = cantidadEntera;
        this.unidad = unidad;
        this.subCategoria = subCategoria;
    }
}
