package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.PosicionRankingResponse;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;
import ar.edu.utn.frba.service.rankingService.Interface.RankingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rankings")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @PostMapping("/mensual/{anio}/{mes}")
    public RankingDonantesResponse generarRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.generarRankingMensual(anio, mes);
    }

    @GetMapping("/mensual/{anio}/{mes}")
    public RankingDonantesResponse obtenerRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.obtenerRankingMensual(anio, mes);
    }

    @GetMapping("/mensual/{anio}/{mes}/top-tres")
    public List<PosicionRankingResponse> obtenerTopTresRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.obtenerTopTresRankingMensual(anio, mes);
    }

    @PostMapping("/historico")
    public RankingDonantesResponse generarRankingHistorico() {
        return rankingService.generarRankingHistorico();
    }

    @GetMapping("/historico")
    public RankingDonantesResponse obtenerRankingHistorico() {
        return rankingService.obtenerRankingHistorico();
    }
}
