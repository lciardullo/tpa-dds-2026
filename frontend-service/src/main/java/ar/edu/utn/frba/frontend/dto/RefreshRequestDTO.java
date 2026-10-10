package ar.edu.utn.frba.frontend.dto;

// Cuerpo de POST /api/auth/refresh y /api/auth/logout.
public record RefreshRequestDTO(String refreshToken) {
}