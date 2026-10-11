package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

// Respuesta de POST /api/v1/logistica/planificador/solicitudes (202 Accepted).
@JsonIgnoreProperties(ignoreUnknown = true)
public record SolicitudPlanificacionDTO(List<String> requestIds, String motivo) {
}
