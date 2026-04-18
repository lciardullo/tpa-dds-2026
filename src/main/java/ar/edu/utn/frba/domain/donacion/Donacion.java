package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;
import java.util.ArrayList;
import java.util.List;

public class Donacion {
    private String descripcion;
    private List<BienDonado> bienesDonados;

    public Donacion(String descripcion) {
        this.descripcion = descripcion;
        this.bienesDonados = new ArrayList<>();
    }

    public void agregarBien(BienDonado unBien) {
        this.bienesDonados.add(unBien);
<<<<<<< Updated upstream
    }


    public List<DonacionSegmentada> segmentarDonaciones() {
        List<DonacionSegmentada> donacionesFinales = new ArrayList<>();

        for (BienDonado bien : this.bienesDonados) {
            boolean fueAgrupado = false;


            for (DonacionSegmentada donacion : donacionesFinales) {
                if (donacion.puedeAgruparA(bien)) {
                    donacion.sumarCantidad(bien.getCantidad());
                    fueAgrupado = true;
                    break;
                }
            }

            if (!fueAgrupado) {
                donacionesFinales.add(new DonacionSegmentada(bien));
            }
        }

        return donacionesFinales;
    }
}


=======
    }

    public List<DonacionSegmentada> segmentarDonaciones() {
        List<DonacionSegmentada> donacionesFinales = new ArrayList<>();
        for (BienDonado bien : this.bienesDonados) {
            boolean fueAgrupado = false;
            for (DonacionSegmentada donacion : donacionesFinales) {
                if (donacion.puedeAgruparA(bien)) {
                    donacion.sumarCantidad(bien.getCantidad());
                    fueAgrupado = true;
                    break;
                }
            }
            if (!fueAgrupado) {
                donacionesFinales.add(new DonacionSegmentada(bien));
            }
        }
        return donacionesFinales;
    }
}
>>>>>>> Stashed changes
