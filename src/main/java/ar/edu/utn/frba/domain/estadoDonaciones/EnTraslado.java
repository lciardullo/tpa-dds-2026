package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class EnTraslado implements EstadoDonacion {
    @Override
    public void asignar(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya se encuentra en traslado.");
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya se encuentra en traslado.");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya se encuentra en traslado.");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        donacion.cambiarDeEstado(new Entregada(), null);
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        donacion.cambiarDeEstado(new EntregaFallida(), justificacion);
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya está en traslado.");
    }
}
