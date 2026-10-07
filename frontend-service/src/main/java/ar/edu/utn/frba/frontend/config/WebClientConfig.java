package ar.edu.utn.frba.frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    WebClient webClient() {
        return WebClient.builder()
                .filter(tokenFilter())
                .build();
    }

    // Único punto por donde pasan todas las llamadas a los microservicios.
    // TODO: cuando exista el login, tomar el JWT de la sesión del usuario y agregar acá
    //  el header "Authorization: Bearer <token>". El token nunca debe llegar al browser.
    private ExchangeFilterFunction tokenFilter() {
        return (request, next) -> next.exchange(request);
    }
}