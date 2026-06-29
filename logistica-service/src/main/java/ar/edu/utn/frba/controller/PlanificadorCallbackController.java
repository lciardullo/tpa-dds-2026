package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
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
    private final PlanificacionRutas planificacionRutas;

    public PlanificadorCallbackController(PlanificadorCallbackService planificadorCallbackService,
                                          PlanificacionRutas planificacionRutas) {
        this.planificadorCallbackService = planificadorCallbackService;
        this.planificacionRutas = planificacionRutas;
    }

    @PostMapping("/callback")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResultadoPlanificacion recibirResultadoPlanificacion(@RequestBody PlanningResultDto resultado) {
        ResultadoPlanificacion resultadoPlanificacion = planificacionRutas.adaptarResultado(resultado);
        return planificadorCallbackService.registrarResultado(resultadoPlanificacion);
    }

    @GetMapping("/callbacks")
    public List<ResultadoPlanificacion> listarResultadosRecibidos() {
        return planificadorCallbackService.listarResultadosRecibidos();
    }
}
