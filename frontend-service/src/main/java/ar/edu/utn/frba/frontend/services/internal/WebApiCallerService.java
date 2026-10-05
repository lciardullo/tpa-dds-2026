package ar.edu.utn.frba.frontend.services.internal;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Service
public class WebApiCallerService {

    // Sin timeout, un microservicio colgado dejaría colgada la página. Al vencer, block lanza una RuntimeException
    // que las vistas ya manejan (Intento / ErroresApi).
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public WebApiCallerService(WebClient webClient) {
        this.webClient = webClient;
    }

    public <T> T get(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> List<T> getList(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(responseType)
                .collectList()
                .block(TIMEOUT);
    }

    public <T> T post(String url, Object body, Class<T> responseType) {
        return webClient.post()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T postSinBody(String url, Class<T> responseType) {
        return webClient.post()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T patch(String url, Object body, Class<T> responseType) {
        return webClient.patch()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T patchSinBody(String url, Class<T> responseType) {
        return webClient.patch()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T put(String url, Object body, Class<T> responseType) {
        return webClient.put()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public void delete(String url) {
        webClient.delete()
                .uri(url)
                .retrieve()
                .bodyToMono(Void.class)
                .block(TIMEOUT);
    }
}