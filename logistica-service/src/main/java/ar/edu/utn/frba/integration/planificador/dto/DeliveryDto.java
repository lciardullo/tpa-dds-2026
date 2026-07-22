package ar.edu.utn.frba.integration.planificador.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DeliveryDto(
        String deliveryCode,
        Double latitude,
        Double longitude,
        String address,
        @JsonProperty("WeightKg") Double weightKg,
        @JsonProperty("VolumeM3") Double volumeM3
) {
}
