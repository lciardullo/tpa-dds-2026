package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

public class EnDeposito implements EstadoDonacion {

    @Override
    public void asignar(DonacionSegmentada donacion) {
        donacion.transicionarA(new Asignada(), null);
    }
}
