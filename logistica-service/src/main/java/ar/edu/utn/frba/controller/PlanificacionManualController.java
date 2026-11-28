package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.controller.dto.SolicitudPlanificacionManualResponse;
import ar.edu.utn.frba.service.planificacion.PlanificacionRutasProgramadaService;
import ar.edu.utn.frba.service.planificacion.ResultadoSolicitudPlanificacion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/logistica/planificador")
public class PlanificacionManualController {

    private final PlanificacionRutasProgramadaService planificacionRutasProgramadaService;

    public PlanificacionManualController(PlanificacionRutasProgramadaService planificacionRutasProgramadaService) {
        this.planificacionRutasProgramadaService = planificacionRutasProgramadaService;
    }

    @PostMapping("/solicitudes")
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "planning.requested", value = "Planificación solicitada")
    public ResponseEntity<SolicitudPlanificacionManualResponse> solicitar() {
        ResultadoSolicitudPlanificacion resultado = planificacionRutasProgramadaService.solicitarPlanificacion();
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new SolicitudPlanificacionManualResponse(resultado.requestIds(), resultado.motivo()));
    }
}
