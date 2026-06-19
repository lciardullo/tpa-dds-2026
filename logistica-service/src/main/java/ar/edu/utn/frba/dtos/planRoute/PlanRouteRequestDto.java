package ar.edu.utn.frba.dtos.planRoute;

import java.util.List;

public record PlanRouteRequestDto(
        String requestId,
        TimeWindowDto timeWindow,
        WarehouseDto warehouse,
        List<DeliveryDto> deliveries,
        List<TruckDto> trucks
) {
}
