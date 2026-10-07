package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Notificación de notificaciones-service. fechaCreacion llega como texto ISO o como número (millis),
// según cómo serialice el servicio un java.util.Date, por eso es Object y se interpreta al mostrarla.
@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificacionDTO(String id, String mensaje, Object fechaCreacion, Boolean leida) {
}
