package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Donacion {
    private Long id;
    private Long idDonante;
    private String descripcion;
    private List<BienDonado> bienesDonados;

    public Donacion(long idDonante, String descripcion) {
        this.idDonante = idDonante;
        this.descripcion = descripcion;
        this.bienesDonados = new ArrayList<>();
    }

    public void agregarBien(BienDonado unBien) {
        this.bienesDonados.add(unBien);
    }

    public void reemplazarBienes(List<BienDonado> bienesDonados) {
        this.bienesDonados = new ArrayList<>(bienesDonados);
    }

//    public List<DonacionSegmentada> segmentarDonaciones() {
//        List<DonacionSegmentada> donacionesFinales = new ArrayList<>();
//
//        for (BienDonado bien : this.bienesDonados) {
//            boolean fueAgrupado = false;
//
//
//            for (DonacionSegmentada donacion : donacionesFinales) {
//                if (donacion.puedeAgruparA(bien)) {
//                    donacion.sumarCantidad(bien.getCantidad());
//                    fueAgrupado = true;
//                    break;
//                }
//            }
//
//            if (!fueAgrupado) {
//                donacionesFinales.add(new DonacionSegmentada(bien));
//            }
//        }
//
//        return donacionesFinales;
//    }
}
