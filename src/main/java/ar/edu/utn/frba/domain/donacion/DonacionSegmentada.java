package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DonacionSegmentada {

    private String descripcion;
    private BigDecimal cantidadDecimal;
    private LocalDate fechaVencimiento;
    private Estado estadoArticulo;
    private int cantidad;
    private UnidadMedida unidad;
    private SubCategoria subCategoria;

    public DonacionSegmentada(String descripcion, BigDecimal cantidadDecimal, LocalDate fechaVencimiento, Estado estadoArticulo, int cantidad, UnidadMedida unidad, SubCategoria subCategoria) {
        this.descripcion = descripcion;
        this.cantidadDecimal = cantidadDecimal;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoArticulo = estadoArticulo;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.subCategoria = subCategoria;
    }
}
