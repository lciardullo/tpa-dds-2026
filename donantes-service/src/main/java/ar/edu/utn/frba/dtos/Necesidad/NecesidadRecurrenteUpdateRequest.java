package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

public record NecesidadRecurrenteUpdateRequest(
        long id,
        SubCategoria subCategoria,
        String descripcion,
        Double cantRequerida,
        Frecuencia frecuencia
) {

}
