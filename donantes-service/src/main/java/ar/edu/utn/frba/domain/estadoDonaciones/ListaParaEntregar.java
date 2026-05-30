package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class ListaParaEntregar implements EstadoDonacion {
    @Override
    public void ponerEnTraslado(DonacionSegmentada donacion) {
        donacion.transicionarA(new EnTraslado(), null);
    }
}
