package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;
import java.util.List;

public class EntregaFallida extends EstadoDonacion {
    public EntregaFallida() {
        this.nombre = "Entrega Fallida";
        this.estadosFuturos = List.of(new EnDeposito());
    }

}
