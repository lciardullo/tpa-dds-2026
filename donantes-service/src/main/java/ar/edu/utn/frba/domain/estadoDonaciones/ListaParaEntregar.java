package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;
import java.util.List;

public class ListaParaEntregar extends EstadoDonacion {

    public ListaParaEntregar() {
        this.nombre = "Lista Para Entregar";
        this.estadosFuturos = List.of(EnTraslado.class);
    }
}
