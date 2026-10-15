package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CamionDTO(
        Long id,
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg,
        boolean activo,
        String identificadorGps) {
    public CamionDTO(Long id, String patente, int capacidadVolumenM3, int alturaM,
                     int capacidadCargaKg, boolean activo) {
        this(id, patente, capacidadVolumenM3, alturaM, capacidadCargaKg, activo, null);
    }
}
