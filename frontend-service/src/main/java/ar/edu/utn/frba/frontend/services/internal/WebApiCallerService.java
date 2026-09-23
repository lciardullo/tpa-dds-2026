package ar.edu.utn.frba.frontend.services.internal;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class WebApiCallerService {

    private final WebClient webClient;

    public WebApiCallerService() {
        this.webClient = WebClient.builder().build();
    }

    public <T> T get(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }

    public <T> List<T> getList(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(responseType)
                .collectList()
                .block();
    }

    public <T> T post(String url, Object body, Class<T> responseType) {
        return webClient.post()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }

    public <T> T put(String url, Object body, Class<T> responseType) {
        return webClient.put()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }

    public void delete(String url) {
        webClient.delete()
                .uri(url)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}