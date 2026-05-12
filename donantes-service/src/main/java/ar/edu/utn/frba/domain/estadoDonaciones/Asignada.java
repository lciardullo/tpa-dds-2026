package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class Asignada implements EstadoDonacion {

    @Override
    public void asignar(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya se encuentra asignada.");
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion){
        donacion.cambiarDeEstado(new ListaParaEntregar(), null);
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        throw new IllegalStateException("Antes de ser trasladada, debe planificarse la ruta");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación debe estar 'En Traslado' para poder entregarse.");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        throw new IllegalStateException("La donación no está en traslado para registrar una falla.");
    }

    @Override
    public void marcarVencida( DonacionSegmentada donacion){
        throw new IllegalStateException("La donación ya fue asignada.");
    }
}
