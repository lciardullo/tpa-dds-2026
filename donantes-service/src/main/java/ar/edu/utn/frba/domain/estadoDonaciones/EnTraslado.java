package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;

public class EnTraslado extends EstadoDonacion {

    public EnTraslado() {
        this.nombre = "En Traslado";
        this.estadosFuturos = Arrays.asList(EntregaFallida.class, Entregada.class, EnRevision.class);
    }
}
