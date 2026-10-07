package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UbicacionCamionDTO(
        Long id,
        Long camionId,
        Double latitud,
        Double longitud,
        Double velocidadKmh,
        LocalDateTime fechaHoraReporte) {
}
