package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class PlanificadorRutasAdapter {

    private PlanificacionRutas planificacionRutas;

    public ResultadoPlanificacion solicitarPlanificacion(List<Camion> camiones, List<Donacion> donaciones) {
        return this.planificacionRutas.solicitarPlanificacion(camiones, donaciones);
    }
}
