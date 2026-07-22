package ar.edu.utn.frba.dtos.ruta;

import ar.edu.utn.frba.dtos.entrega.EntregaRequest;

import java.util.List;

public record RutaCreateRequest(
        String descripcion,
        Long camionId,
        Long choferId,
        List<EntregaRequest> entregas
) {
}
