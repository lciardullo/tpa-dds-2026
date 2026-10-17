package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.List;

public class EntregaFallida extends EstadoDonacion {
    public EntregaFallida() {
        this.nombre = "Entrega Fallida";
        this.estadosFuturos = List.of(EnDeposito.class, Asignada.class, EnRevision.class);
    }

}
