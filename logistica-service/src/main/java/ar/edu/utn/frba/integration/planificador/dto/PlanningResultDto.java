package ar.edu.utn.frba.integration.planificador.dto;

import java.util.List;

public record PlanningResultDto(
        List<RouteResultDto> routes,
        List<UnassignedDeliveryDto> unassignedDeliveries
) {
}
