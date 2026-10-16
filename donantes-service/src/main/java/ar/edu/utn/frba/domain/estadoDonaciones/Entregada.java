package ar.edu.utn.frba.domain.estadoDonaciones;

import java.util.List;

public class Entregada extends EstadoDonacion {


    public Entregada() {
        this.nombre = "Entregada";
        this.estadosFuturos = List.of(EnRevision.class);
    }
}
