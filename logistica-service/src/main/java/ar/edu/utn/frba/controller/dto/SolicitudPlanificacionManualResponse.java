package ar.edu.utn.frba.controller.dto;

import java.util.List;

public record SolicitudPlanificacionManualResponse(
        List<String> requestIds,
        String motivo
) {
}
