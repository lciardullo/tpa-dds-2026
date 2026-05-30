package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public interface EstadoDonacion {
    default void asignar(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede asignar la donación en el estado actual: " + this.getClass().getSimpleName());
    }

    default void planificarRuta(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede planificar ruta en el estado actual: " + this.getClass().getSimpleName());
    }

    default void ponerEnTraslado(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede poner en traslado en el estado actual: " + this.getClass().getSimpleName());
    }

    default void marcarEntregada(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede marcar como entregada en el estado actual: " + this.getClass().getSimpleName());
    }

    default void fallarEntrega(DonacionSegmentada donacion, String justificacion) {
        throw new IllegalStateException("No se puede fallar la entrega en el estado actual: " + this.getClass().getSimpleName());
    }

    default void marcarVencida(DonacionSegmentada donacion) {
        throw new IllegalStateException("No se puede marcar como vencida en el estado actual: " + this.getClass().getSimpleName());
    }
}

