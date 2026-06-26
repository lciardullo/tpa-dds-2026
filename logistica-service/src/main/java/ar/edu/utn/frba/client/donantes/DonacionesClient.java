package ar.edu.utn.frba.client.donantes;

import java.util.Arrays;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class DonacionesClient {

    private final RestClient restClient;

    public DonacionesClient(@Value("${services.donantes.base-url:http://localhost:8083/api/v1/donaciones}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void marcarListaParaEntregar(Long donacionSegmentadaId) {
        cambiarEstado(donacionSegmentadaId, "/segmentadas/{id}/lista-para-entregar", "lista para entregar");
    }

    public void marcarEnTraslado(Long donacionSegmentadaId) {
        cambiarEstado(donacionSegmentadaId, "/segmentadas/{id}/en-traslado", "en traslado");
    }

    private void cambiarEstado(Long donacionSegmentadaId, String uri, String estadoDestino) {
        try {
            restClient.patch()
                    .uri(uri, donacionSegmentadaId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion " + donacionSegmentadaId + " como " + estadoDestino);
        }
    }

    public List<DonacionSegmentadaResponse> obtenerTodasLasDonacionesSegmentadasAsignadas(){
        try {
            DonacionSegmentadaResponse[] response = restClient.get()
                    .uri("/segmentadas/asignadas")
                    .retrieve()
                    .body(DonacionSegmentadaResponse[].class);

            return response != null ? Arrays.asList(response) : List.of();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudieron obtener las donaciones segmentadas asignadas");
        }
    }
}
