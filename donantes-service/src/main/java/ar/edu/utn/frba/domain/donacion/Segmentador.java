package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;

import java.util.ArrayList;
import java.util.List;

public class Segmentador {

    public static List<DonacionSegmentada> segmentarDonacion(Donacion donacion) {
        List<DonacionSegmentada> donaciones = new ArrayList<>();
        for (BienDonado bien : donacion.getBienesDonados()) {
            donaciones.add(new DonacionSegmentada(bien, donacion.getIdDonante()));
        }
        return donaciones;
    }
}
