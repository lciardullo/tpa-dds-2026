package ar.edu.utn.frba.frontend.security;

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

// Único punto donde el JWT del usuario se adjunta a las llamadas a los microservicios
// ("Authorization: Bearer <token>"). Ningún ApiService ni WebApiCallerService lo repite.
// El token sale de la sesión del servidor; nunca pasa por el Model ni llega al browser.
//
// Los servicios se llaman con block() desde el hilo de la request, así que este filtro corre en ese
// mismo hilo y puede ver la sesión. Si no hay request/sesión/token (visitante anónimo, landing) la
// llamada sale sin header: ahí NO se toca la sesión, para no crear una por cada visitante anónimo.
@Component
public class TokenRelayFilter implements ExchangeFilterFunction {

    private final SesionUsuario sesion;

    public TokenRelayFilter(SesionUsuario sesion) {
        this.sesion = sesion;
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        String token = tokenActual();
        if (token == null || request.headers().getFirst(HttpHeaders.AUTHORIZATION) != null) {
            return next.exchange(request);
        }
        return next.exchange(ClientRequest.from(request)
                .headers(headers -> headers.setBearerAuth(token))
                .build());
    }

    private String tokenActual() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes servletAttrs)) {
            return null;
        }
        HttpServletRequest httpRequest = servletAttrs.getRequest();
        if (httpRequest.getSession(false) == null) {
            return null;
        }
        return sesion.accessToken();
    }
}
