package ar.edu.utn.frba.dtos.camion;

public record CamionResponse(
        Long id,
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg,
        boolean activo
) {
}
