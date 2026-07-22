package ar.edu.utn.frba.dtos.donacion;

import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;

public record DonacionAsignadaResponse(
        Long id,
        Long idEntidadBeneficiaria,
        Long idDonacion,
        BienDonadoResponse bienDonado,
        DireccionResponse direccionEntidad
) {}
