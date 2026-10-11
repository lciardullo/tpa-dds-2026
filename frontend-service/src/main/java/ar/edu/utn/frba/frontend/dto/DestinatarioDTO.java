package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Destinatario de notificaciones-service: idExterno es el id del donante o de la entidad en su servicio de origen.
@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinatarioDTO(String id, String idExterno, String nombre) {
}
