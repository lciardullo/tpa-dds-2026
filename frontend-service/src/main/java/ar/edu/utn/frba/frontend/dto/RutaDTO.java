package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RutaDTO(
        Long id,
        String descripcion,
        CamionDTO camion,
        ChoferDTO chofer,
        List<EntregaDTO> entregas,
        String estado,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin) {
}
