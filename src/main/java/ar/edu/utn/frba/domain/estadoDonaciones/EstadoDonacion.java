package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public interface EstadoDonacion {
    void asignar(DonacionSegmentada donacion);
    void planificarRuta(DonacionSegmentada donacion);
    void ponerEnTraslado(DonacionSegmentada donacion);
    void marcarEntregada(DonacionSegmentada donacion);
    void fallarEntrega(DonacionSegmentada donacion, String justificacion);
    void marcarVencida(DonacionSegmentada donacion);
}

