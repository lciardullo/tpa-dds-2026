package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoriaDTO(
        Long id,
        String nombre,
        boolean requiereEstado,
        boolean requiereFechaVencimiento,
        List<SubCategoriaResumenDTO> subCategorias) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubCategoriaResumenDTO(Long id, String nombre) {
    }
}
