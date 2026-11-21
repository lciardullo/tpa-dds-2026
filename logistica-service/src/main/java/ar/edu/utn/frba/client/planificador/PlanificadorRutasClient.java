package ar.edu.utn.frba.client.planificador;

import ar.edu.utn.frba.integration.planificador.dto.PlanRouteRequestDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanRouteResponseDto;
import ar.edu.utn.frba.integration.planificador.dto.GetRouteStatusResponseDto;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PlanificadorRutasClient {

    private static final Logger log = LoggerFactory.getLogger(PlanificadorRutasClient.class);

    private final RestClient restClient;
    private final String planEndpoint;
    private final String statusEndpoint;
    private final String apiKey;

    public PlanificadorRutasClient(
            @Value("${services.planificador-rutas.base-url:http://localhost:8090}") String baseUrl,
            @Value("${services.planificador-rutas.plan-endpoint:/api/v1/routes/plan}") String planEndpoint,
            @Value("${services.planificador-rutas.status-endpoint:/api/v1/routes/plan/{id}}") String statusEndpoint,
            @Value("${services.planificador-rutas.api-key:}") String apiKey) {
        this.restClient = RestClient.builder()
                .requestInterceptor(new ar.edu.utn.frba.observability.ServiceCallLog("planificador"))
                .baseUrl(baseUrl)
                .build();
        this.planEndpoint = planEndpoint;
        this.statusEndpoint = statusEndpoint;
        this.apiKey = apiKey;
    }

    public PlanRouteResponseDto solicitarPlanificacion(PlanRouteRequestDto request) {
        try {
            log.info("Planificador: enviando solicitud requestId={} entregas={} camiones={}",
                    request.requestId(), request.deliveries().size(), request.trucks().size());
            PlanRouteResponseDto response = restClient.post()
                    .uri(planEndpoint)
                    .header(HttpHeaders.AUTHORIZATION, bearerToken())
                    .body(request)
                    .retrieve()
                    .body(PlanRouteResponseDto.class);
            log.info("Planificador: respuesta solicitud requestId={} status={}",
                    response == null ? request.requestId() : response.requestId(),
                    response == null ? "SIN_BODY" : response.status());
            return response;
        } catch (RestClientException e) {
            log.warn("Planificador: fallo al enviar solicitud requestId={}", request.requestId(), e);
            throw new BusinessException("No se pudo enviar el lote de donaciones al planificador externo");
        }
    }

    public GetRouteStatusResponseDto consultarEstado(String requestId) {
        try {
            log.debug("Planificador: consultando estado requestId={}", requestId);
            GetRouteStatusResponseDto response = restClient.get()
                    .uri(statusEndpoint, requestId)
                    .header(HttpHeaders.AUTHORIZATION, bearerToken())
                    .retrieve()
                    .body(GetRouteStatusResponseDto.class);
            log.debug("Planificador: estado recibido requestId={} status={}", requestId,
                    response == null ? "SIN_BODY" : response.status());
            return response;
        } catch (RestClientException e) {
            log.warn("Planificador: fallo al consultar estado requestId={}", requestId, e);
            throw new BusinessException("No se pudo consultar el estado de la planificacion " + requestId);
        }
    }

    private String bearerToken() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException("La api key del planificador de rutas es obligatoria");
        }
        return "Bearer " + apiKey;
    }
}
