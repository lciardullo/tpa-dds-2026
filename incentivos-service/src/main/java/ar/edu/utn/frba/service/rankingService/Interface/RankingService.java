package ar.edu.utn.frba.service.rankingService.Interface;

import ar.edu.utn.frba.dto.response.RankingDonantesResponse;

public interface RankingService {

    RankingDonantesResponse generarRankingMensual(int anio, int mes);

    RankingDonantesResponse generarRankingHistorico();

    RankingDonantesResponse obtenerRankingMensual(int anio, int mes);

    RankingDonantesResponse obtenerRankingHistorico();
}
