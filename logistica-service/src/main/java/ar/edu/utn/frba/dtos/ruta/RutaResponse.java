package ar.edu.utn.frba.dtos.ruta;

import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;

import java.time.LocalDateTime;
import java.util.List;

public record RutaResponse(
        Long id,
        String descripcion,
        CamionResponse camion,
        ChoferResponse chofer,
        List<EntregaResponse> entregas,
        EstadoRuta estado,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin
) {
}
