package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class RankingMensualDonantes {

    private Long id;
    private Periodo periodo;
    private LocalDateTime generadoEn;
    private List<PosicionRankingMensual> posiciones;

    public List<PosicionRankingMensual> obtenerTopTres() {

        if (this.posiciones == null) {
            return List.of();
        }

        return this.posiciones.stream()
                .limit(3)
                .toList();
    }
}
