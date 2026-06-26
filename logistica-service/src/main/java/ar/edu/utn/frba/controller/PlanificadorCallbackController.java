package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.planRoute.PlanificadorCallbackRecord;
import ar.edu.utn.frba.dtos.planRoute.PlanningResultDto;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logistica/planificador")
public class PlanificadorCallbackController {

    private final PlanificadorCallbackService planificadorCallbackService;

    public PlanificadorCallbackController(PlanificadorCallbackService planificadorCallbackService) {
        this.planificadorCallbackService = planificadorCallbackService;
    }

    @PostMapping("/callback")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PlanificadorCallbackRecord recibirResultadoPlanificacion(@RequestBody PlanningResultDto resultado) {
        return planificadorCallbackService.registrarResultado(resultado);
    }

    @GetMapping("/callbacks")
    public List<PlanificadorCallbackRecord> listarResultadosRecibidos() {
        return planificadorCallbackService.listarResultadosRecibidos();
    }
}
