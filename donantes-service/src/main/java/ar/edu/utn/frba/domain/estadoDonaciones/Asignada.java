package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class Asignada implements EstadoDonacion {

    @Override
    public void planificarRuta(DonacionSegmentada donacion) {
        donacion.transicionarA(new ListaParaEntregar(), null);
    }

    @Override
    public void marcarVencida(DonacionSegmentada donacion) {
        donacion.transicionarA(new Vencida(), null); [
    }
}
