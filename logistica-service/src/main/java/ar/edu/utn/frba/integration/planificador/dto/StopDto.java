package ar.edu.utn.frba.integration.planificador.dto;

public record StopDto(
        Double stopNumber,
        String deliveryCode,
        String estimatedArrivalTime
) {
}
