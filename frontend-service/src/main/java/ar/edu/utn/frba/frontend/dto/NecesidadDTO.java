package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Necesidad extraordinaria o recurrente (frecuencia solo viene en las recurrentes).
// El back no devuelve el id ni la entidad dueña de la necesidad.
@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDTO(
        String descripcion,
        DonacionDTO.SubCategoriaDTO subCategoria,
        Double cantRequerida,
        String frecuencia) {
}
