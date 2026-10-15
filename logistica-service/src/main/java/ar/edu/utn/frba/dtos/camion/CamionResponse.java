package ar.edu.utn.frba.dtos.camion;

public record CamionResponse(
        Long id,
        String patente,
        int capacidadVolumenM3,
        int alturaM,
        int capacidadCargaKg,
        boolean activo,
        String identificadorGps
) {
    public CamionResponse(Long id, String patente, int capacidadVolumenM3, int alturaM,
                          int capacidadCargaKg, boolean activo) {
        this(id, patente, capacidadVolumenM3, alturaM, capacidadCargaKg, activo, null);
    }
}
