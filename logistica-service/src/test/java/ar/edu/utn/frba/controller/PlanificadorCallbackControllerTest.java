package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.integration.planificador.dto.RouteResultDto;
import ar.edu.utn.frba.integration.planificador.dto.RoutingWebhookDto;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import ar.edu.utn.frba.service.callback.ValidacionFirmaWebhookService;
import ar.edu.utn.frba.service.planificacion.ProcesamientoResultadoPlanificacionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PlanificadorCallbackControllerTest {

    @Mock
    private PlanificadorCallbackService planificadorCallbackService;

    @Mock
    private ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService;

    private final ValidacionFirmaWebhookService validacionFirmaWebhookService =
            new ValidacionFirmaWebhookService("secret-test");

    private final ObjectMapper objectMapper = new ObjectMapper();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"sha256=bad", "sha256="})
    void firmaAusenteOInvalidaNoProcesaLaPlanificacion(String firma) {
        PlanificadorCallbackController controller = new PlanificadorCallbackController(
                planificadorCallbackService,
                procesamientoResultadoPlanificacionService,
                validacionFirmaWebhookService,
                objectMapper
        );
        String rawBody = "{\"event_type\":\"routing.completed\"}";
        ResponseEntity<?> response = controller.recibirResultadoPlanificacion(firma, rawBody);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(procesamientoResultadoPlanificacionService, planificadorCallbackService);
    }

    @Test
    void deberiaProcesarWebhookValido() throws Exception {
        PlanificadorCallbackController controller = new PlanificadorCallbackController(
                planificadorCallbackService,
                procesamientoResultadoPlanificacionService,
                validacionFirmaWebhookService,
                objectMapper
        );
        RoutingWebhookDto webhook = new RoutingWebhookDto(
                "evt-1",
                "routing.completed",
                "req-1",
                "2026-07-04T00:00:00.000Z",
                new PlanningResultDto(List.of(
                        new RouteResultDto("1", "route-1", "2026-07-05T10:00:00.000Z", "2026-07-05T11:00:00.000Z", 10d, 60d, List.of())
                ), List.of()),
                null
        );
        String rawBody = objectMapper.writeValueAsString(webhook);
        String firma = "sha256=" + validacionFirmaWebhookService.calcularFirmaHex(rawBody);
        ResponseEntity<?> response = controller.recibirResultadoPlanificacion(firma, rawBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(procesamientoResultadoPlanificacionService).procesarResultadoExitoso(eq("req-1"), eq(webhook.data()));
    }

    @Test
    void deberiaResponder400SiElPayloadNoEsValido() {
        PlanificadorCallbackController controller = new PlanificadorCallbackController(
                planificadorCallbackService,
                procesamientoResultadoPlanificacionService,
                validacionFirmaWebhookService,
                objectMapper
        );
        String rawBody = "{no-es-json}";
        String firma = "sha256=" + validacionFirmaWebhookService.calcularFirmaHex(rawBody);
        ResponseEntity<?> response = controller.recibirResultadoPlanificacion(firma, rawBody);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertInstanceOf(ar.edu.utn.frba.controller.dto.WebhookErrorResponse.class, response.getBody());
        verifyNoInteractions(procesamientoResultadoPlanificacionService, planificadorCallbackService);
    }
}
