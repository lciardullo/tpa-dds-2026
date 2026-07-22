package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;

public record EntidadBeneficiariaRequest(
        Long id,
        String razonSocial,
        DireccionRequest direccion
) {
}
