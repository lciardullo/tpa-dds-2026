package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Misión de un donante (GET /misiones/{donanteId}). estado: BLOQUEADA, EN_PROGRESO, COMPLETADA o PERDIDA.
@JsonIgnoreProperties(ignoreUnknown = true)
public record MisionDTO(Long id, String nombre, String descripcion, int progresoActual, int objetivo, String estado) {
}
