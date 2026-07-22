package ar.edu.utn.frba.dtos.commonDto;

public record DireccionRequest(
        String calle,
        String numero,
        String ciudad,
        String provincia,
        double latitud,
        double longitud
) {
}
