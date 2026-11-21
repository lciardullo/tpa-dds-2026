package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dto.response.PosicionRankingResponse;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;
import ar.edu.utn.frba.service.rankingService.Interface.RankingService;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "ranking.monthly.generated", value = "Ranking mensual generado")
    public RankingDonantesResponse generarRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.generarRankingMensual(anio, mes);
    }

    @GetMapping("/mensual/{anio}/{mes}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'SERVICE') or hasAuthority('VER_RANKING')")
    public RankingDonantesResponse obtenerRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.obtenerRankingMensual(anio, mes);
    }

    @GetMapping("/mensual/{anio}/{mes}/top-tres")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'SERVICE') or hasAuthority('VER_RANKING')")
    public List<PosicionRankingResponse> obtenerTopTresRankingMensual(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.obtenerTopTresRankingMensual(anio, mes);
    }

    @PostMapping("/historico")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "ranking.historic.generated", value = "Ranking histórico generado")
    public RankingDonantesResponse generarRankingHistorico() {
        return rankingService.generarRankingHistorico();
    }

    @GetMapping("/historico")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'SERVICE') or hasAuthority('VER_RANKING')")
    public RankingDonantesResponse obtenerRankingHistorico() {
        return rankingService.obtenerRankingHistorico();
    }
}
