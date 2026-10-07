package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.springframework.http.HttpStatus;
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
    public void procesarDonacion(@RequestBody DonacionProcesada donacionProcesada) {
        donanteService.procesarDonacion(donacionProcesada);
    }
}
