package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Necesidad extraordinaria o recurrente (frecuencia solo viene en las recurrentes).
@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDTO(
        String descripcion,
        DonacionDTO.SubCategoriaDTO subCategoria,
        Double cantRequerida,
        String frecuencia,
        Long idEntidadBeneficiaria, Long id, Double cantRecibida, Double cantPendiente,
        Double porcentajeCubierto, Boolean satisfecha, java.time.LocalDate inicioPeriodo,
        java.time.LocalDate proximaRenovacion) {
}
