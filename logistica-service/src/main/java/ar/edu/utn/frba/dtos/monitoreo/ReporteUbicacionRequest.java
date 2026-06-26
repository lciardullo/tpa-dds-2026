package ar.edu.utn.frba.dtos.monitoreo;

import java.time.LocalDateTime;

public record ReporteUbicacionRequest(
        Long camionId,
        Double latitud,
        Double longitud,
        Double velocidadKmh,
        LocalDateTime fechaHora
) {
}
