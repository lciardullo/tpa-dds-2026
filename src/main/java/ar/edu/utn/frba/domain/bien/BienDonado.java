package ar.edu.utn.frba.domain.bien;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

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
        this.cantidad = cantidad;
        this.fotoUrl = fotoUrl;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoArticulo = estadoArticulo;
        this.unidad = unidad;
        this.subCategoria = subCategoria;
    }

    public void asociarFoto(String fotoUrl) {
    }

    public Boolean esPerecedero() {
        return null;
    }
}
