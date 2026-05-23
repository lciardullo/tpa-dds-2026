package ar.edu.utn.frba.schedulers;

import ar.edu.utn.frba.service.donanteService.Interface.DonanteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InteraccionDonanteScheduler {
    private final DonanteService donanteService;

    public InteraccionDonanteScheduler(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @Scheduled(fixedRate = 300000) // 300000 ms = 5 minutos
    public void evaluarDonantesSinInteraccion() {
        this.donanteService.donantesSinInteraccionEnLosUltimos20Dias()
                .forEach(donante -> this.donanteService.notificarDonanteSinInteraccion(donante));
    }

}
