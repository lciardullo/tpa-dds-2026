package ar.edu.utn.frba.dtos.donante;

public record DireccionRequest(
        String calle,
        String numero,
        String ciudad,
        String provincia
) {
}

