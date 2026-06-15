package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;

public record EntregaResponse(
        Long id,
        DireccionResponse direccion,
        EntidadBeneficiariaResponse entidadBeneficiaria,
        DonacionResponse donacion
) {
}
