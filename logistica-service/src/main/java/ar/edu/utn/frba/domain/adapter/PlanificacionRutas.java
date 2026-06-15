package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;

import java.util.List;

public interface PlanificacionRutas {

    ResultadoPlanificacion solicitarPlanificacion(List<Camion> camiones, List<Donacion> donaciones);
}
