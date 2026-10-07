package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsigniaDTO(Long id, String nombre, String descripcion) {
}
