package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import lombok.Getter;

import java.util.List;

@Getter
public class CamionEntregaPlanificada {

    private final Camion camion;
    private final List<Entrega> entregas;

    public CamionEntregaPlanificada(Camion camion, List<Entrega> entregas) {
        this.camion = camion;
        this.entregas = entregas == null ? List.of() : List.copyOf(entregas);
    }
}
