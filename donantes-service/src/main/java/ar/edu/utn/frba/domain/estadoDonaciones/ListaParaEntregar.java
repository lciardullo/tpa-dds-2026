package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class ListaParaEntregar implements EstadoDonacion {
    @Override
    public void asignar(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue asignada.");
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya se encuentra planificada.");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        donacion.cambiarDeEstado(new EnTraslado(), null);
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación debe estar en traslado para poder entregarse.");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        throw new IllegalStateException("La donación aún no salió del depósito para que falle su entrega.");
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación se encuentra lista para entregar");
    }
}
