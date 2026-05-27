package ar.edu.utn.frba.service.rankingService.Interface;

import ar.edu.utn.frba.dto.response.PosicionRankingResponse;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;

import java.util.List;

public interface RankingService {

    RankingDonantesResponse generarRankingMensual(int anio, int mes);

    RankingDonantesResponse generarRankingHistorico();

    RankingDonantesResponse obtenerRankingMensual(int anio, int mes);

    List<PosicionRankingResponse> obtenerTopTresRankingMensual(int anio, int mes);

    RankingDonantesResponse obtenerRankingHistorico();
}
