package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class RankingDonantesActivos {

    private Long id;
    private Periodo periodo;
    private LocalDateTime generadoEn;
    private List<PosicionRankingActivo> posiciones;
}
