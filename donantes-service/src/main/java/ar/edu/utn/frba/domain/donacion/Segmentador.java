package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;

public class Segmentador {

    public static List<DonacionSegmentada> segmentarDonacion(Donacion donacion) {
        Map<ClaveSegmentacion, BienDonado> bienesAgrupados = new LinkedHashMap<>();
        for (BienDonado bien : donacion.getBienesDonados()) {
            ClaveSegmentacion clave = ClaveSegmentacion.de(bien);
            bienesAgrupados.merge(clave, bien, (existente, nuevo) ->
                    existente.conCantidad(existente.getCantidad().add(nuevo.getCantidad())));
        }
        return bienesAgrupados.values().stream()
                .map(bien -> {
                    bien.asignarDonacion(donacion);
                    return new DonacionSegmentada(bien, donacion.getIdDonante());
                })
                .toList();
    }

    private record ClaveSegmentacion(SubCategoria subCategoria, LocalDate fechaVencimiento,
                                     Estado estado, UnidadMedida unidad) {
        static ClaveSegmentacion de(BienDonado bien) {
            SubCategoria sub = bien.getSubCategoria();
            return new ClaveSegmentacion(sub,
                    sub.requiereFechaVencimiento() ? bien.getFechaVencimiento() : null,
                    sub.requiereEstado() ? bien.getEstadoArticulo() : null,
                    bien.getUnidad());
        }
    }
}
