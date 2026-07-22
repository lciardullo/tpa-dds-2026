package ar.edu.utn.frba.dtos.camion;

public record CamionCreateRequest(
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg
) {
}
