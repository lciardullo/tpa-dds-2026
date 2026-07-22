package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;

import java.util.List;

public interface PlanificacionRutas {

    String solicitarPlanificacion(List<Camion> camiones, List<Entrega> entregas);

    EstadoSolicitudPlanificacion consultarEstado(String requestId);
}
