package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class RankingDonantes {

    private Long id;
    private Periodo periodo;
    private LocalDateTime generadoEn;
    private List<PosicionRanking> posiciones;

    public RankingDonantes() {
    }

    public RankingDonantes(Periodo periodo, LocalDateTime generadoEn, List<PosicionRanking> posiciones) {
        this.periodo = periodo;
        this.generadoEn = generadoEn;
        this.posiciones = posiciones;
    }

    public List<PosicionRanking> obtenerTopTres() {

        if (this.posiciones == null) {
            return List.of();
        }

        return this.posiciones.stream()
                .limit(3)
                .toList();
    }
}
