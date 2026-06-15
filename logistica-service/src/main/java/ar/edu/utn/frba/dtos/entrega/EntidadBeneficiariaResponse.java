package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;

public record EntidadBeneficiariaResponse(
        String razonSocial,
        DireccionResponse direccion
) {
}
