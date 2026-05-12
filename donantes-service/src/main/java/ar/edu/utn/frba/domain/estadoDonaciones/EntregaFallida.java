package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class EntregaFallida implements EstadoDonacion {
    @Override
    public void asignar(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación falló su entrega. Debe volver al depósito para ser asignada");
    }

    @Override
    public void planificarRuta(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación se encuentra en estado entrega fallida, no se puede planificar una  ruta");
    }

    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación se encuentra en estado entrega fallida, no se puede trasladar");
    }

    @Override
    public void marcarEntregada(DonacionSegmentada donacion){
        throw new IllegalStateException("La entrega ya fue documentada como fallida, no se puede cambiar a entregada.");
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion){
        throw new IllegalStateException("La donación ya se encuentra en estado de entrega fallida.");
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion){
        throw new IllegalStateException("La donación se encuentra en estado de entrega fallida.");
    }
}
