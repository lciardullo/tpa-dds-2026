package ar.edu.utn.frba.frontend.dto;

// Cuerpo de POST /api/auth del auth-service (AuthController lo lee como Map con estas dos claves).
public record LoginRequestDTO(String username, String password) {
}