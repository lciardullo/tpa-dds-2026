package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.adapter.CamionEntregaPlanificada;
import ar.edu.utn.frba.domain.adapter.DatosRutasPlanificadas;
import ar.edu.utn.frba.domain.adapter.PlanificadorRutasAdapter;
import ar.edu.utn.frba.domain.adapter.TransformadorPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.integration.planificador.dto.RoutingWebhookDto;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logistica/planificador")
public class PlanificadorCallbackController {

    private final PlanificadorCallbackService planificadorCallbackService;
    private final PlanificadorRutasAdapter planificadorRutasAdapter;
    private final TransformadorPlanificacion transformadorPlanificacion;
    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;

    public PlanificadorCallbackController(PlanificadorCallbackService planificadorCallbackService,
                                          PlanificadorRutasAdapter planificadorRutasAdapter,
                                          TransformadorPlanificacion transformadorPlanificacion,
                                          CamionRepository camionRepository,
                                          EntregaRepository entregaRepository) {
        this.planificadorCallbackService = planificadorCallbackService;
        this.planificadorRutasAdapter = planificadorRutasAdapter;
        this.transformadorPlanificacion = transformadorPlanificacion;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
    }

    @PostMapping("/callback")
    public ResponseEntity<Void> recibirResultadoPlanificacion(@RequestBody RoutingWebhookDto webhook) {
        if (webhook == null || webhook.eventType() == null) {
            return ResponseEntity.badRequest().build();
        }

        if ("routing.completed".equalsIgnoreCase(webhook.eventType())
                && webhook.data() != null
        ) {
            procesarResultadoExitoso(webhook.data());
        }

        return ResponseEntity.ok().build();
    }

    private void procesarResultadoExitoso(PlanningResultDto resultado) {
        DatosRutasPlanificadas datosRutasPlanificadas = planificadorRutasAdapter.adaptarDatosRutasPlanificadas(resultado);
        List<RutaPlanificada> rutasPlanificadas = transformadorPlanificacion.transformar(
                completarAsignacionesPlanificadas(datosRutasPlanificadas)
        );
        ResultadoPlanificacion resultadoPlanificacion = new ResultadoPlanificacion();
        rutasPlanificadas.forEach(resultadoPlanificacion::agregarRutaPlanificada);
        planificadorCallbackService.registrarResultado(resultadoPlanificacion);
    }

    @GetMapping("/callbacks")
    public List<ResultadoPlanificacion> listarResultadosRecibidos() {
        return planificadorCallbackService.listarResultadosRecibidos();
    }

    private List<CamionEntregaPlanificada> completarAsignacionesPlanificadas(DatosRutasPlanificadas datosRutasPlanificadas) {
        if (datosRutasPlanificadas == null || datosRutasPlanificadas.getRutas().isEmpty()) {
            return List.of();
        }

        return datosRutasPlanificadas.getRutas().stream()
                .map(ruta -> new CamionEntregaPlanificada(
                        getCamionOrThrow(ruta.getCamionId()),
                        ruta.getEntregasIds().stream()
                                .map(this::getEntregaOrThrow)
                                .toList()
                ))
                .toList();
    }

    private Camion getCamionOrThrow(Long camionId) {
        return camionRepository.findById(camionId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro camion con id " + camionId));
    }

    private Entrega getEntregaOrThrow(Long entregaId) {
        return entregaRepository.findById(entregaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entrega con id " + entregaId));
    }
}
