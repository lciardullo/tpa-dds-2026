package ar.edu.utn.frba.domain.resultadoPlanificacion;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ResultadoPlanificacion {

    private List<RutaPlanificada> rutasPlanificadas;

    public ResultadoPlanificacion() {
        this.rutasPlanificadas = new ArrayList<>();
    }

    public void agregarRutaPlanificada(RutaPlanificada rutaPlanificada) {
        this.rutasPlanificadas.add(rutaPlanificada);
    }
}
