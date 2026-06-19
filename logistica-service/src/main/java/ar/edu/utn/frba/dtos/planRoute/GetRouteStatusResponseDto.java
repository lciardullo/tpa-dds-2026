package ar.edu.utn.frba.dtos.planRoute;

public record GetRouteStatusResponseDto(
        String requestId,
        String status,
        String createdAt,
        String updatedAt,
        PlanningResultDto result,
        RoutingErrorDto error
) {
}
