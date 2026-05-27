package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.RankingDonantes;

import java.util.Optional;

public interface RankingRepository {

    RankingDonantes save(RankingDonantes ranking);

    RankingDonantes saveHistorico(RankingDonantes ranking);

    Optional<RankingDonantes> findRankingMensual(int anio, int mes);

    Optional<RankingDonantes> findRankingHistorico();
}
