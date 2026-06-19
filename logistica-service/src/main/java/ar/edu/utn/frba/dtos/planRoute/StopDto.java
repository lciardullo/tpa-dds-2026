package ar.edu.utn.frba.dtos.planRoute;

public record StopDto(
        Double stopNumber,
        String deliveryCode,
        String estimatedArrivalTime
) {
}
