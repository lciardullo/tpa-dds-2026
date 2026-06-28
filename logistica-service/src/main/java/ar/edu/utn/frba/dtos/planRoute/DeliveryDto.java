package ar.edu.utn.frba.dtos.planRoute;

import com.fasterxml.jackson.annotation.JsonAlias;

public record DeliveryDto(
        String deliveryCode,
        Double latitude,
        Double longitude,
        String address,
        @JsonAlias("WeightKg") Double weightKg,
        @JsonAlias("VolumeM3") Double volumeM3
) {
}
