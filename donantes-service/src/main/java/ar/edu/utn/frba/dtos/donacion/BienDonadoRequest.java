package ar.edu.utn.frba.dtos.donacion;

import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BienDonadoRequest(
        String descripcion,
        BigDecimal cantidad,
        String fotoUrl,
        LocalDate fechaVencimiento,
        Estado estadoArticulo,
        UnidadMedida unidad,
        Long subCategoriaId,
        BigDecimal pesoKg,
        BigDecimal volumenM3
) {
}
