package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.security.TokenRelayFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    // Único WebClient para los microservicios de negocio. Todas las llamadas pasan por TokenRelayFilter,
    // que agrega "Authorization: Bearer <JWT de la sesión>". (El auth-service usa su propio WebClient sin filtro.)
    @Bean
    WebClient webClient(TokenRelayFilter tokenRelayFilter) {
        return WebClient.builder()
                .filter(ServiceCallLogging.filter(null))
                .filter(tokenRelayFilter)
                .build();
    }
}
