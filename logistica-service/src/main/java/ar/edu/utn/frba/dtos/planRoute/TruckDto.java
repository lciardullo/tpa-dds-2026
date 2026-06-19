package ar.edu.utn.frba.dtos.planRoute;

public record TruckDto(
        String truckId,
        Double weightCapacityKg,
        Double volumeCapacityM3
) {
}
