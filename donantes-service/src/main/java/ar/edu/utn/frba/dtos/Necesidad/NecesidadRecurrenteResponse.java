package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

public record NecesidadRecurrenteResponse(
        String descripcion,
        SubCategoria subCategoria,
        Double cantRequerida,
        Frecuencia frecuencia
) {
}
