package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;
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
    private UnidadMedida unidad;
    private SubCategoria subCategoria;

<<<<<<< Updated upstream

=======
>>>>>>> Stashed changes
    public DonacionSegmentada(BienDonado bienInicial) {
        this.descripcion = "Donación segmentada";
        this.subCategoria = bienInicial.getSubCategoria();
        this.fechaVencimiento = bienInicial.getFechaVencimiento();
        this.estadoArticulo = bienInicial.getEstadoArticulo();
        this.cantidad = bienInicial.getCantidad();
        this.unidad = bienInicial.getUnidad();
    }

    public boolean puedeAgruparA(BienDonado unBien) {
<<<<<<< Updated upstream
        if (!this.subCategoria.equals(unBien.getSubCategoria())) {
            return false;
        }

        if (this.subCategoria.getEsPerecedero()) {
            if (!this.fechaVencimiento.equals(unBien.getFechaVencimiento())) {
                return false;
            }
        }
        if (this.subCategoria.getRequiereEstado()) {
            if (this.estadoArticulo != unBien.getEstadoArticulo()) {
                return false;
            }
        }

=======
        if (!this.subCategoria.equals(unBien.getSubCategoria())) return false;

        if (this.subCategoria.getEsPerecedero()) {
            if (!this.fechaVencimiento.equals(unBien.getFechaVencimiento())) return false;
        }
        if (this.subCategoria.getRequiereEstado()) {
            if (this.estadoArticulo != unBien.getEstadoArticulo()) return false;
        }
>>>>>>> Stashed changes
        return true;
    }

    public void sumarCantidad(BigDecimal cantidadExtra) {
        this.cantidad = this.cantidad.add(cantidadExtra);
    }

<<<<<<< Updated upstream
    public SubCategoria getSubCategoria() {
        return subCategoria;
    }

    public LocalDate getFechaVencimiento() {

        return fechaVencimiento;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }
}
=======
    public BigDecimal getCantidad() { return cantidad; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public SubCategoria getSubCategoria() { return subCategoria; }

}
>>>>>>> Stashed changes
