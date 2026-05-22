package ar.edu.utn.frba.service.ranking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RankingScheduler {

    @Scheduled(cron = "0 0 0 1 * *")
    public void generarRankingMensual() {

        System.out.println(
                "Generando ranking mensual de donantes..."
        );
    }
}