package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.LoginRequestDTO;
import ar.edu.utn.frba.frontend.dto.CambioPasswordForm;
import ar.edu.utn.frba.frontend.dto.RefreshRequestDTO;
import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

// Habla con el auth-service. Usa su propio WebClient SIN el filtro de token: login y refresh
// son las llamadas que justamente consiguen el token, no pueden depender de tenerlo.
@Service
public class AuthApiClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public AuthApiClient(@Value("${services.auth.base-url}") String authServiceUrl) {
        this.webClient = WebClient.builder().baseUrl(authServiceUrl)
                .filter(ar.edu.utn.frba.frontend.config.ServiceCallLogging.filter("auth-service")).build();
    }

    // 401 = credenciales inválidas, 429 = demasiados intentos: salen como WebClientResponseException.
    public TokenResponseDTO login(String username, String password) {
        return webClient.post()
                .uri("/api/auth")
                .bodyValue(new LoginRequestDTO(username, password))
                .retrieve()
                .bodyToMono(TokenResponseDTO.class)
                .block(TIMEOUT);
    }

    // El auth-service rota el refresh token: hay que guardar el nuevo y descartar el anterior.
    public TokenResponseDTO refresh(String refreshToken) {
        return webClient.post()
                .uri("/api/auth/refresh")
                .bodyValue(new RefreshRequestDTO(refreshToken))
                .retrieve()
                .bodyToMono(TokenResponseDTO.class)
                .block(TIMEOUT);
    }

    public void logout(String refreshToken) {
        webClient.post()
                .uri("/api/auth/logout")
                .bodyValue(new RefreshRequestDTO(refreshToken))
                .retrieve()
                .toBodilessEntity()
                .block(TIMEOUT);
    }

    public void cambiarPassword(CambioPasswordForm form) {
        webClient.post()
                .uri("/api/auth/password")
                .bodyValue(form)
                .retrieve()
                .toBodilessEntity()
                .block(TIMEOUT);
    }
}
