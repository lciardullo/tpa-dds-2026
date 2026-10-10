package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import java.time.Duration;

// Único punto donde el JWT del usuario se adjunta a las llamadas a los microservicios
// ("Authorization: Bearer <token>"). Ningún ApiService ni WebApiCallerService lo repite.
// El token sale de la sesión del servidor; nunca pasa por el Model ni llega al browser.
//
// Además:
//  - Renueva el access token (refresh) un poco ANTES de que venza, así el usuario no nota el vencimiento.
//  - Si la sesión ya no se puede sostener (token vencido sin refresh válido) o un servicio responde
//    401/403 al token enviado, deja la marca ATTR_RECHAZO en la request. Los controllers y servicios
//    atrapan las excepciones de las llamadas (Intento / ErroresApi), así que no hay una excepción que
//    propagar: SesionRechazadaInterceptor lee la marca y decide (login o página 403).
//
// Los servicios se llaman con block() desde el hilo de la request, así que este filtro corre en ese
// mismo hilo y puede ver la sesión. Si no hay request/sesión/token (visitante anónimo, landing) la
// llamada sale sin header: ahí NO se toca la sesión, para no crear una por cada visitante anónimo.
@Component
public class TokenRelayFilter implements ExchangeFilterFunction {

    // Valor: Integer con el status que lo originó (401 o 403).
    public static final String ATTR_RECHAZO = TokenRelayFilter.class.getName() + ".RECHAZO";

    static final Duration MARGEN_RENOVACION = Duration.ofSeconds(30);

    private final SesionUsuario sesion;
    private final AuthApiClient authApi;
    private final JwtPayloadParser parser;

    public TokenRelayFilter(SesionUsuario sesion, AuthApiClient authApi, JwtPayloadParser parser) {
        this.sesion = sesion;
        this.authApi = authApi;
        this.parser = parser;
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        HttpServletRequest http = requestConSesion();
        if (http == null) {
            return next.exchange(request);
        }

        String token = sesion.tokenVigente(MARGEN_RENOVACION, this::renovar);
        if (token != null && sesion.vencida()) {
            // No se pudo renovar y ya venció: no tiene sentido mandarlo. La sesión está muerta.
            http.setAttribute(ATTR_RECHAZO, 401);
            token = null;
        }
        if (token == null || request.headers().getFirst(HttpHeaders.AUTHORIZATION) != null) {
            return next.exchange(request);
        }

        String bearer = token;
        return next.exchange(ClientRequest.from(request).headers(h -> h.setBearerAuth(bearer)).build())
                .doOnNext(respuesta -> {
                    int status = respuesta.statusCode().value();
                    if (status == 401 || status == 403) {
                        http.setAttribute(ATTR_RECHAZO, status);   // 401 manda a login; 403 muestra la página 403
                    }
                });
    }

    private SesionUsuario.Credenciales renovar(String refreshToken) {
        TokenResponseDTO tokens = authApi.refresh(refreshToken);   // el auth-service rota el refresh: se guarda el nuevo
        if (tokens == null || tokens.accessToken() == null) {
            return null;
        }
        return new SesionUsuario.Credenciales(tokens.accessToken(), tokens.refreshToken(), parser.parsear(tokens.accessToken()));
    }

    private HttpServletRequest requestConSesion() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes servletAttrs)) {
            return null;
        }
        HttpServletRequest http = servletAttrs.getRequest();
        return http.getSession(false) == null ? null : http;
    }
}
