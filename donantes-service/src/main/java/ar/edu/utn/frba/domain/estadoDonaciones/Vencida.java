package ar.edu.utn.frba.domain.estadoDonaciones;

import java.util.List;

public class Vencida extends EstadoDonacion {

    public Vencida() {
        this.nombre = "Vencida";
        this.estadosFuturos = List.of();
    }
}
