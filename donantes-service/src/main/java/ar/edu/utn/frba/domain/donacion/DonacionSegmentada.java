package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.domain.estadoDonaciones.Vencida;
import ar.edu.utn.frba.domain.historialDeEstado.HistorialDeEstado;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class DonacionSegmentada {
    private Long id;
    private Long idDonacion;
    private Long idDonante;
    private BienDonado bienDonado;
    private List<HistorialDeEstado> historialDeEstados;
    private Date fechaAsignacion;
    private List<ResultadoAsignacion> listaCandidatos;
    private EstadoDonacion estadoActual;
    private Long idEntidadBenediciaria;


    public DonacionSegmentada(BienDonado bienInicial, long iddonante) {
        this.historialDeEstados = new ArrayList<>();
        this.bienDonado = bienInicial;
        this.idDonante = iddonante;
        this.fechaAsignacion = null;
        this.listaCandidatos = null;
        this.estadoActual= null;
        this.transicionarA(new EnDeposito(), null);

    }

//    public boolean puedeAgruparA(BienDonado unBien) {
//        if (!this.subCategoria.equals(unBien.getSubCategoria())) {
//            return false;
//        }
//
//        if (this.subCategoria.getEsPerecedero()) {
//            if (!this.fechaVencimiento.equals(unBien.getFechaVencimiento())) {
//                return false;
//            }
//        }
//        if (this.subCategoria.getRequiereEstado()) {
//            if (this.estadoArticulo != unBien.getEstadoArticulo()) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public void sumarCantidad(BigDecimal cantidadExtra) {
//        this.cantidad = this.cantidad.add(cantidadExtra);
//    }
//
    public void transicionarA(EstadoDonacion nuevoEstado, String justificacion) {
        if (this.estadoActual != null) {
            this.estadoActual.validarTransicion(nuevoEstado);
        }

        this.setEstadoActual(nuevoEstado);
        HistorialDeEstado nuevoRegistro = new HistorialDeEstado(nuevoEstado, justificacion);
        this.historialDeEstados.add(new HistorialDeEstado(nuevoEstado, justificacion));
    }


    public EstadoDonacion getEstadoActual() {
        if (this.historialDeEstados.isEmpty()) {
            return null;
        }
        return this.historialDeEstados.getLast().getEstadoDonacion();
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
