package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.RankingDonantes;
import ar.edu.utn.frba.repository.RankingRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RankingRepositoryImp implements RankingRepository {

    private final List<RankingDonantes> rankings = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public RankingDonantes save(RankingDonantes ranking) {
        if (ranking.getId() == null) {
            ranking.setId(generadorId.siguiente());
        }

        rankings.removeIf(existing ->
                esMismoMensual(existing, ranking.getPeriodo().getAnio(), ranking.getPeriodo().getMes()));
        rankings.add(ranking);
        return ranking;
    }

    @Override
    public RankingDonantes saveHistorico(RankingDonantes ranking) {
        if (ranking.getId() == null) {
            ranking.setId(generadorId.siguiente());
        }

        rankings.removeIf(this::esHistorico);
        rankings.add(ranking);
        return ranking;
    }

    @Override
    public Optional<RankingDonantes> findRankingMensual(int anio, int mes) {
        return rankings.stream()
                .filter(ranking -> esMismoMensual(ranking, anio, mes))
                .findFirst();
    }

    @Override
    public Optional<RankingDonantes> findRankingHistorico() {
        return rankings.stream()
                .filter(this::esHistorico)
                .findFirst();
    }

    private boolean esMismoMensual(RankingDonantes ranking, int anio, int mes) {
        return !esHistorico(ranking)
                && ranking.getPeriodo() != null
                && ranking.getPeriodo().getAnio() == anio
                && ranking.getPeriodo().getMes() == mes;
    }

    private boolean esHistorico(RankingDonantes ranking) {
        return ranking.getPeriodo() != null
                && ranking.getPeriodo().getAnio() == 0
                && ranking.getPeriodo().getMes() == 0;
    }
}
