package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;

import java.time.LocalDateTime;

public record EntregaResponse(
        Long id,
        DireccionResponse direccion,
        double pesoKg,
        double volumenM3,
        EstadoEntrega estado,
        LocalDateTime fechaEntrega,
        boolean replanificable,
        EntidadBeneficiariaResponse entidadBeneficiaria,
        DonacionResponse donacion,
        Long idDonacionSegmentada
) {
}
