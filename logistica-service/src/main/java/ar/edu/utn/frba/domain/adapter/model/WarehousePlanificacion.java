package ar.edu.utn.frba.domain.adapter.model;

import lombok.Getter;

@Getter
public class WarehousePlanificacion {

    private final Double latitude;
    private final Double longitude;
    private final String address;

    public WarehousePlanificacion(Double latitude, Double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }
}
