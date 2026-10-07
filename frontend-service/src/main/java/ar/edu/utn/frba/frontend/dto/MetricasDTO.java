package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

// GET /metricas/{donanteId} (incentivos-service). categoriaActual: COLABORADOR, SOSTENEDOR o TRANSFORMADOR.
@JsonIgnoreProperties(ignoreUnknown = true)
public record MetricasDTO(
        UUID donanteId,
        int totalDonaciones,
        int totalMisionesCompletadas,
        int totalOrganizacionesAyudadas,
        String categoriaActual,
        String impactoAcumulado) {
}
