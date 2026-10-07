package ar.edu.utn.frba.frontend.dto;

// Body de PUT /api/v1/camiones (logistica-service): el id viaja en el body.
public record CamionUpdateDTO(Long id, String patente, int capacidadVolumenM3, int alturaM, int capacidadCargaKg) {
}
