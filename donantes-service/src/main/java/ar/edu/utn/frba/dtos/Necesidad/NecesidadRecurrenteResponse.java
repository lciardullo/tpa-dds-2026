package ar.edu.utn.frba.dtos.Necesidad;

import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

public record NecesidadRecurrenteResponse(
        String descripcion,
        SubCategoriaResponse subCategoria,
        Double cantRequerida,
        Frecuencia frecuencia,
        Long idEntidadBeneficiaria,
        Long id, Double cantRecibida, double cantPendiente, double porcentajeCubierto,
        boolean satisfecha, java.time.LocalDate inicioPeriodo, java.time.LocalDate proximaRenovacion
) {
}
