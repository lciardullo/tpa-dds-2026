package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.controller.dto.SolicitudPlanificacionManualResponse;
import ar.edu.utn.frba.service.planificacion.PlanificacionRutasProgramadaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logistica/planificador")
public class PlanificacionManualController {

    private final PlanificacionRutasProgramadaService planificacionRutasProgramadaService;

    public PlanificacionManualController(PlanificacionRutasProgramadaService planificacionRutasProgramadaService) {
        this.planificacionRutasProgramadaService = planificacionRutasProgramadaService;
    }

    @PostMapping("/solicitudes")
    public ResponseEntity<SolicitudPlanificacionManualResponse> solicitar() {
        List<String> requestIds = planificacionRutasProgramadaService.solicitarPlanificacion();
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new SolicitudPlanificacionManualResponse(requestIds));
    }
}
