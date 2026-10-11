package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Respuesta de login y refresh del auth-service. Estos tokens viven solo en la sesión del servidor.
@JsonIgnoreProperties(ignoreUnknown = true)
public record TokenResponseDTO(String accessToken, String refreshToken) {
}