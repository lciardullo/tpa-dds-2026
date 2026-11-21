package ar.edu.utn.frba.service.ranking;

import ar.edu.utn.frba.service.rankingService.Interface.RankingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@Service
public class RankingScheduler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RankingScheduler.class);

    private final RankingService rankingService;

    public RankingScheduler(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Scheduled(cron = "0 0 0 1 * *")
    public void generarRankingMensual() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        rankingService.generarRankingMensual(mesAnterior.getYear(), mesAnterior.getMonthValue());

        log.info("operation=ranking.monthly outcome=success month={}", mesAnterior);
    }
}
