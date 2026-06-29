package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;

public interface PlanificacionRutas {

    void solicitarPlanificacion(SolicitudPlanificacionRutas solicitud);

    EstadoSolicitudPlanificacion consultarEstado(String requestId);

    ResultadoPlanificacion adaptarResultado(PlanningResultDto resultado);
}
