package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Respuesta de GET /api/v1/donaciones/segmentadas/asignadas.
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaDTO(
        Long id,
        Long idEntidadBeneficiaria,
        Long idDonacion,
        DonacionDTO.BienDonadoDTO bienDonado) {
}
