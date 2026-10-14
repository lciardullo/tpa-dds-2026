package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;

public record NecesidadExtraordinariaResponse(
        String descripcion,
        SubCategoriaResponse subCategoria,
        Double cantRequerida,
        Long idEntidadBeneficiaria
) {
}
