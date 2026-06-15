package ar.edu.utn.frba.dtos.camion;

public record CamionUpdateRequest(
        Long id,
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg
) {
}
