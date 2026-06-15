package ar.edu.utn.frba.dtos.ruta;

import ar.edu.utn.frba.dtos.entrega.EntregaRequest;

import java.util.List;

public record RutaUpdateRequest(
        Long id,
        String descripcion,
        Long camionId,
        Long choferId,
        List<EntregaRequest> entregas
) {
}
