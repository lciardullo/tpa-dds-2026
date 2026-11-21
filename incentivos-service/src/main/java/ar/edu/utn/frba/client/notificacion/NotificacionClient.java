package ar.edu.utn.frba.client.notificacion;

import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificacionClient {

    private final RestClient restClient;

    public NotificacionClient(@Value("${services.notificaciones.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .requestInterceptor(new ar.edu.utn.frba.observability.ServiceCallLog("notificaciones-service"))
                .baseUrl(baseUrl)
                .build();
    }

    public void crearNotificacion(NotificationCreateRequest request) {
        try {
            restClient.post()
                    .uri("/api/v1/notificaciones")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo crear la notificacion para la entidad beneficiaria");
        }
    }
}
