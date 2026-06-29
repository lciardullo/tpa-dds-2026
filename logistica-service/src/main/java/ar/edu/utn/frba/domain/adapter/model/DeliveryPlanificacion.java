package ar.edu.utn.frba.domain.adapter.model;

public record DeliveryPlanificacion(
        String deliveryCode,
        Double latitude,
        Double longitude,
        String address,
        Double weightKg,
        Double volumeM3
) {
}
