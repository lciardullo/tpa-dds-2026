package ar.edu.utn.frba.dtos.planRoute;

import java.util.List;

public record PlanningResultDto(
        List<RouteResultDto> routes,
        List<UnassignedDeliveryDto> unassignedDeliveries
) {
}
