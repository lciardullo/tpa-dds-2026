package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;

public record EstadoSolicitudPlanificacion(
        String requestId,
        String status,
        ResultadoPlanificacion resultado,
        String error
) {
}
