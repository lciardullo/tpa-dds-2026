package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

public record NecesidadExtraordinariaUpdateRequest(
        long id,
        SubCategoria subCategoria,
        String descripcion,
        Double cantRequerida
) {
}
