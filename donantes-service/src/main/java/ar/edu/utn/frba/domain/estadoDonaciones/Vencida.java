package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;

public class Vencida extends EstadoDonacion {

    public Vencida() {
        this.nombre = "Vencida";
        this.estadosFuturos = null;
    }
}
