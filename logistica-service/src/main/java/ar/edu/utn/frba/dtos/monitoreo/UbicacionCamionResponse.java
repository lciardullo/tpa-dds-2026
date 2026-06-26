package ar.edu.utn.frba.dtos.monitoreo;

import java.time.LocalDateTime;

public record UbicacionCamionResponse(
        Long id,
        Long camionId,
        Double latitud,
        Double longitud,
        Double velocidadKmh,
        LocalDateTime fechaHoraRecepcion,
        LocalDateTime fechaHoraReporte
) {
}
