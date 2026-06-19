package ar.edu.utn.frba.dtos.planRoute;

public record DeliveryDto(
        String deliveryCode,
        Double latitude,
        Double longitude,
        String address,
        Double WeightKg,
        Double VolumeM3
) {
}
