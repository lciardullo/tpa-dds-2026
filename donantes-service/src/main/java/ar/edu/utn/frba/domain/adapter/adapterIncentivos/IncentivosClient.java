package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class IncentivosClient {

    private final RestClient restClient;

    public IncentivosClient(@Value("${services.incentivos.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void sincronizarDonante(DonantePerfilSyncRequest request) {
        try {
            restClient.put()
                    .uri("/donantes/{donanteId}/sincronizacion", request.donanteId())
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            System.err.println("No se pudo sincronizar el donante con incentivos-service: " + e.getMessage());
        }
    }

    public void procesarDonacion(DonacionProcesadaRequest request) {
        try {
            restClient.post()
                    .uri("/donaciones/procesadas")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            System.err.println("No se pudo enviar la donacion a incentivos-service: " + e.getMessage());
        }
    }
}
