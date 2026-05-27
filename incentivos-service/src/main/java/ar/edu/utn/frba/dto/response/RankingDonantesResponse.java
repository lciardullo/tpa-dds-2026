package ar.edu.utn.frba.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record RankingDonantesResponse(
        Long id,
        int anio,
        int mes,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalDateTime generadoEn,
        List<PosicionRankingResponse> posiciones
) {
}
