package ar.edu.utn.frba.domain.resultadoPlanificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.entrega.Entrega;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class RutaPlanificada {

    private Camion camion;
    private List<Entrega> entregas;
    private Chofer chofer;

    public RutaPlanificada(Camion camion) {
        this.camion = camion;
        this.entregas = new ArrayList<>();
    }

    public void agregarEntrega(Entrega entrega) {
        this.entregas.add(entrega);
    }

    public void iniciarRuta() {
    }
}
