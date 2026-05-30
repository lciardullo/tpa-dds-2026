package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

public record NecesidadExtraordinariaCreateResponse(
        Long idEntidadBeneficiaria,
        SubCategoria subCategoria,
        String descripcion,
        Double cantRequerida
) {
}
