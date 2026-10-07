package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CamionDTO(
        Long id,
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg,
        boolean activo) {
}
