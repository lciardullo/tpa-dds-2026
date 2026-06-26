package ar.edu.utn.frba.client.planificador;

import ar.edu.utn.frba.dtos.planRoute.PlanRouteRequestDto;
import ar.edu.utn.frba.dtos.planRoute.PlanRouteResponseDto;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PlanificadorRutasClient {

    private final RestClient restClient;
    private final String planEndpoint;

    public PlanificadorRutasClient(
            @Value("${services.planificador-rutas.base-url:http://localhost:8090}") String baseUrl,
            @Value("${services.planificador-rutas.plan-endpoint:/api/v1/routes/plan}") String planEndpoint) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.planEndpoint = planEndpoint;
    }

    public PlanRouteResponseDto solicitarPlanificacion(PlanRouteRequestDto request) {
        try {
            return restClient.post()
                    .uri(planEndpoint)
                    .body(request)
                    .retrieve()
                    .body(PlanRouteResponseDto.class);
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo enviar el lote de donaciones al planificador externo");
        }
    }
}
