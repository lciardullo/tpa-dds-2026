package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class Vencida implements EstadoDonacion {
    @Override
    public void asignar(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede asignar un bien que ya ha vencido.");
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede planificar la ruta de un bien vencido.");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede trasladar un bien vencido.");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion) {
        throw new IllegalStateException("Error crítico: Se intentó marcar como entregada una donación vencida.");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion) {
        throw new IllegalStateException("La donación ya figura como vencida.");
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion) {
        throw new IllegalStateException("La donación ya se encuentra en estado Vencida.");
    }
}
