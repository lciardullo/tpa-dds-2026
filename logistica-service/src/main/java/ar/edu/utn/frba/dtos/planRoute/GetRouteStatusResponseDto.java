package ar.edu.utn.frba.integration.planificador.dto;

public record GetRouteStatusResponseDto(
        String requestId,
        String status,
        String createdAt,
        String updatedAt,
        PlanningResultDto result,
        RoutingErrorDto error
) {
}
