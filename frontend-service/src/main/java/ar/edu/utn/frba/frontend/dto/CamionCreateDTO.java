package ar.edu.utn.frba.frontend.dto;

// Body de POST /api/v1/camiones (logistica-service). El back guarda volumen, altura y carga como enteros.
public record CamionCreateDTO(String patente, int capacidadVolumenM3, int alturaM, int capacidadCargaKg) {
}
