package ar.edu.utn.frba.dtos.asignacion;

import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;

import java.math.BigDecimal;

public record CandidatoResponse(
        EntidadBeneficiariaResponse entidad,
        BigDecimal puntuacion
) {}