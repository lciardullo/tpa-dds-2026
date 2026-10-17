package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

// Respuesta de GET /rankings/mensual/{anio}/{mes} y GET /rankings/historico (incentivos-service).
@JsonIgnoreProperties(ignoreUnknown = true)
public record RankingDTO(Long id, int anio, int mes, List<PosicionRankingDTO> posiciones) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PosicionRankingDTO(
            UUID donanteId,
            String nombre,
            int posicion,
            int misionesCumplidasEnPeriodo,
            String categoriaAlCierre) {
    }
}
