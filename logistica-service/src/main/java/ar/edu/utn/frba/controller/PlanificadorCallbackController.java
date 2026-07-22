package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.controller.dto.WebhookErrorResponse;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.integration.planificador.dto.RoutingWebhookDto;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import ar.edu.utn.frba.service.callback.ResultadoValidacionFirmaWebhook;
import ar.edu.utn.frba.service.callback.ValidacionFirmaWebhookService;
import ar.edu.utn.frba.service.planificacion.ProcesamientoResultadoPlanificacionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logistica/planificador")
public class PlanificadorCallbackController {

    private final PlanificadorCallbackService planificadorCallbackService;
    private final ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService;
    private final ValidacionFirmaWebhookService validacionFirmaWebhookService;
    private final ObjectMapper objectMapper;

    public PlanificadorCallbackController(PlanificadorCallbackService planificadorCallbackService,
                                          ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService,
                                          ValidacionFirmaWebhookService validacionFirmaWebhookService,
                                          ObjectMapper objectMapper) {
        this.planificadorCallbackService = planificadorCallbackService;
        this.procesamientoResultadoPlanificacionService = procesamientoResultadoPlanificacionService;
        this.validacionFirmaWebhookService = validacionFirmaWebhookService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/callback")
    public ResponseEntity<?> recibirResultadoPlanificacion(
            @RequestHeader(value = "X-Signature", required = false) String signatureHeader,
            @RequestBody String rawBody) {
        ResultadoValidacionFirmaWebhook validacion = validacionFirmaWebhookService.validar(rawBody, signatureHeader);
        if (!validacion.valida()) {
            return ResponseEntity.status(validacion.status())
                    .body(new WebhookErrorResponse(validacion.code(), validacion.message()));
        }

        RoutingWebhookDto webhook;
        try {
            webhook = objectMapper.readValue(rawBody, RoutingWebhookDto.class);
        } catch (JsonProcessingException e) {
            return badRequest("INVALID_PAYLOAD", "El body del webhook no tiene un JSON valido.");
        }

        if (webhook == null || webhook.eventType() == null) {
            return badRequest("INVALID_PAYLOAD", "El webhook debe incluir event_type.");
        }

        if ("routing.completed".equalsIgnoreCase(webhook.eventType()) && webhook.data() != null) {
            procesamientoResultadoPlanificacionService.procesarResultadoExitoso(webhook.requestId(), webhook.data());
        } else if ("routing.failed".equalsIgnoreCase(webhook.eventType())) {
            procesamientoResultadoPlanificacionService.procesarResultadoFallido(webhook.requestId());
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/callbacks")
    public List<ResultadoPlanificacion> listarResultadosRecibidos() {
        return planificadorCallbackService.listarResultadosRecibidos();
    }

    private ResponseEntity<WebhookErrorResponse> badRequest(String code, String message) {
        return ResponseEntity.badRequest().body(new WebhookErrorResponse(code, message));
    }
}
