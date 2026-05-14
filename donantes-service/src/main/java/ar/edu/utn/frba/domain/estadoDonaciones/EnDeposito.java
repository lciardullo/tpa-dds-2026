package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class EnDeposito implements EstadoDonacion {

    @Override
    public void asignar(DonacionSegmentada donacion){
//        donacion.cambiarDeEstado(new Asignada(), null);
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación debe estar asignada para poder planificar la ruta.");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        throw new IllegalStateException("Se debe planificar la ruta para poder poner en traslado");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación debe estar 'Asignada' para poder entregarse.");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        throw new IllegalStateException("La donación debe estar 'Asignada' para poder fallar la entrega.");
    }

    @Override
    public void marcarVencida( DonacionSegmentada donacion){
        donacion.cambiarDeEstado(new Vencida(), null);
    }
}
