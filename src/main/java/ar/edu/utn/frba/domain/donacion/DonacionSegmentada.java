package ar.edu.utn.frba.domain.donacion;
import ar.edu.utn.frba.domain.historialDeEstado.HistorialDeEstado;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import lombok.Getter;


import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class DonacionSegmentada {
    private String descripcion;
    @Getter
    private BigDecimal cantidad;
    @Getter
    private LocalDate fechaVencimiento;
    private Estado estadoArticulo;
    private UnidadMedida unidad;
    @Getter
    private SubCategoria subCategoria;
    @Getter
    private List<HistorialDeEstado> historialDeEstados;

    public DonacionSegmentada(BienDonado bienInicial) {
        this.historialDeEstados = new ArrayList<>();
        this.descripcion = "Donación segmentada";
        this.subCategoria = bienInicial.getSubCategoria();
        this.fechaVencimiento = bienInicial.getFechaVencimiento();
        this.estadoArticulo = bienInicial.getEstadoArticulo();
        this.cantidad = bienInicial.getCantidad();
        this.unidad = bienInicial.getUnidad();
    }

    public boolean puedeAgruparA(BienDonado unBien) {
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
        return true;
    }

    public void sumarCantidad(BigDecimal cantidadExtra) {
        this.cantidad = this.cantidad.add(cantidadExtra);
    }

    public void cambiarDeEstado(EstadoDonacion nuevoEstado, String justificacion){
        HistorialDeEstado nuevoRegistro = new HistorialDeEstado(nuevoEstado, justificacion);
        this.historialDeEstados.add(nuevoRegistro);
    }

    public EstadoDonacion getEstadoActual() {
        if (this.historialDeEstados.isEmpty()) {
            return null;
        }
        return this.historialDeEstados.get(this.historialDeEstados.size() - 1).getEstadoDonacion();
    }
}
