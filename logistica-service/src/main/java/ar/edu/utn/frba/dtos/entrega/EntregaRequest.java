package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;

public record EntregaRequest(
        DireccionRequest direccion,
        EntidadBeneficiariaRequest entidadBeneficiaria,
        DonacionRequest donacion,
        double pesoKg,
        double volumenM3
) {
}
