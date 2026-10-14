package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

public record NecesidadRecurrenteResponse(
        String descripcion,
        SubCategoriaResponse subCategoria,
        Double cantRequerida,
        Frecuencia frecuencia,
        Long idEntidadBeneficiaria
) {
}
