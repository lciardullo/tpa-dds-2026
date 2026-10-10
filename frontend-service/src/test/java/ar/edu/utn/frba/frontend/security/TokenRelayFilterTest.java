package ar.edu.utn.frba.frontend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TokenRelayFilterTest {

    private final SesionUsuario sesion = new SesionUsuario();
    private final TokenRelayFilter filter = new TokenRelayFilter(sesion);
    private final AtomicReference<ClientRequest> enviada = new AtomicReference<>();
    private final ExchangeFunction next = req -> {
        enviada.set(req);
        return Mono.empty();
    };

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void requestConSesion() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.getSession(true);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));
    }

    private ClientRequest salida(String... authorization) {
        ClientRequest.Builder b = ClientRequest.create(HttpMethod.GET, URI.create("http://donantes/api/v1/rubros"));
        if (authorization.length > 0) {
            b.header(HttpHeaders.AUTHORIZATION, authorization[0]);
        }
        return b.build();
    }

    private void iniciarSesion() {
        sesion.iniciar("jwt-del-usuario", "refresh", new TokenInfo("ana", List.of("DONANTE"), Instant.now().plusSeconds(900)));
    }

    @Test
    void agregaElBearerDeLaSesion() {
        requestConSesion();
        iniciarSesion();

        filter.filter(salida(), next).block();

        assertEquals("Bearer jwt-del-usuario", enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void sinTokenLaLlamadaSaleSinHeader() {
        requestConSesion();   // sesión sin login

        filter.filter(salida(), next).block();

        assertNull(enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void visitanteAnonimoSinSesionNoCreaSesionNiLlevaHeader() {
        MockHttpServletRequest req = new MockHttpServletRequest();   // sin sesión
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));

        filter.filter(salida(), next).block();

        assertNull(enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
        assertNull(req.getSession(false));
    }

    @Test
    void fueraDeUnaRequestNoFalla() {
        filter.filter(salida(), next).block();   // p. ej. un hilo propio, sin RequestContext

        assertNull(enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void noPisaUnAuthorizationQueYaTrae() {
        requestConSesion();
        iniciarSesion();

        filter.filter(salida("Bearer otro"), next).block();

        assertEquals("Bearer otro", enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
    }
}
