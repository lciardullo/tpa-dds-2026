package ar.edu.utn.frba.integration.planificador.dto;

public record TruckDto(
        String truckId,
        Double weightCapacityKg,
        Double volumeCapacityM3
) {
}
