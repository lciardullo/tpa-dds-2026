package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class EnTraslado implements EstadoDonacion {
    @Override
    public void marcarEntregada(DonacionSegmentada donacion) {
        donacion.transicionarA(new Entregada(), null); // [cite: 34]
    }

    @Override
    public void fallarEntrega(DonacionSegmentada donacion, String justificacion) {
        if (justificacion == null ) {
            throw new IllegalArgumentException("Debe proporcionar una justificación obligatoria para la entrega fallida.");
        }
        donacion.transicionarA(new EntregaFallida(), justificacion);

        donacion.transicionarA(new EnDeposito(), null);
    }
}
