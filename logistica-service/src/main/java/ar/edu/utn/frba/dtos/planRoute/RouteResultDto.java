package ar.edu.utn.frba.dtos.planRoute;

import java.util.List;

public record RouteResultDto(
        String truckId,
        String assignedRouteId,
        String estimatedStartTime,
        String estimatedEndTime,
        Double totalDistanceKm,
        Double totalDurationMins,
        List<StopDto> stops
) {
}
