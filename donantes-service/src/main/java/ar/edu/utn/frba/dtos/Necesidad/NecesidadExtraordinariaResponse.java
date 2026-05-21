package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

public record NecesidadExtraordinariaResponse(
        String descripcion,
        SubCategoria subCategoria,
        Double cantRequerida
) {
}
