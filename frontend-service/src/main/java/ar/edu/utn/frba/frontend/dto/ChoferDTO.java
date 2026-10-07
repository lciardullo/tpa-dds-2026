package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChoferDTO(Long id, String nombre, String apellido, String dni, String telefono, boolean activo) {
}
