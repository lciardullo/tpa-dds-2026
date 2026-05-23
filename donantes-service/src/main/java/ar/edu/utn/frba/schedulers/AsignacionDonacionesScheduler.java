package ar.edu.utn.frba.schedulers;

import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import ar.edu.utn.frba.service.donanteService.Interface.DonanteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AsignacionDonacionesScheduler {

    private final AsignacionDeDonacionesService asignacionDeDonacionesService;

    public AsignacionDonacionesScheduler(AsignacionDeDonacionesService asignacionDeDonacionesService) {
        this.asignacionDeDonacionesService = asignacionDeDonacionesService;
    }

    @Scheduled(cron = "0 0 2 * * ?") // todos los dias a las 2 am
    public void evaluarAsignaciones() {
        this.asignacionDeDonacionesService.obtenerCandidatosNocturno();

    }

}
