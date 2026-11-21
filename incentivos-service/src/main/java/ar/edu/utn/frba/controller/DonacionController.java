package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private final DonanteService donanteService;

    public DonacionController(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @PostMapping("/procesadas")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "incentive.donation.processed", value = "Donación procesada en Incentivos")
    public void procesarDonacion(@RequestBody DonacionProcesada donacionProcesada) {
        donanteService.procesarDonacion(donacionProcesada);
    }
}
