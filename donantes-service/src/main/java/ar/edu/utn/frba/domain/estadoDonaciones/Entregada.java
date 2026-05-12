package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class Entregada implements EstadoDonacion {
    @Override
    public void asignar(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }

    public void planificarRuta(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue entregada");
    }
}
