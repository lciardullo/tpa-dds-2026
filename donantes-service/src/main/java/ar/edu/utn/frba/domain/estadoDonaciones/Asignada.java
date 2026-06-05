package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;
import java.util.List;

public class Asignada extends EstadoDonacion {
    public Asignada() {
        this.nombre = "Asignada";
        this.estadosFuturos = List.of(new ListaParaEntregar());
    }
}
