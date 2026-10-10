package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TokenRelayFilterTest {

    private final SesionUsuario sesion = new SesionUsuario();
    private final AuthApiClient authApi = mock(AuthApiClient.class);
    private final TokenRelayFilter filter = new TokenRelayFilter(sesion, authApi, new JwtPayloadParser());
    private final AtomicReference<ClientRequest> enviada = new AtomicReference<>();
    private HttpStatus respuestaDelServicio = HttpStatus.OK;
    private final ExchangeFunction next = req -> {
        enviada.set(req);
        return Mono.just(ClientResponse.create(respuestaDelServicio).build());
    };
    private MockHttpServletRequest http;

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void requestConSesion() {
        http = new MockHttpServletRequest();
        http.getSession(true);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(http));
    }

    private ClientRequest salida(String... authorization) {
        ClientRequest.Builder b = ClientRequest.create(HttpMethod.GET, URI.create("http://donantes/api/v1/rubros"));
        if (authorization.length > 0) {
            b.header(HttpHeaders.AUTHORIZATION, authorization[0]);
        }
        return b.build();
    }

    private void iniciarSesion(String access, long venceEnSegundos) {
        Instant exp = Instant.now().plusSeconds(venceEnSegundos);
        sesion.iniciar(access, "refresh-viejo", new TokenInfo("ana", List.of("DONANTE"), exp));
    }

    private String authorizationEnviado() {
        return enviada.get().headers().getFirst(HttpHeaders.AUTHORIZATION);
    }

    @Test
    void agregaElBearerDeLaSesion() {
        requestConSesion();
        iniciarSesion("jwt-del-usuario", 900);

        filter.filter(salida(), next).block();

        assertEquals("Bearer jwt-del-usuario", authorizationEnviado());
        verify(authApi, never()).refresh(anyString());
        assertNull(http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void sinTokenLaLlamadaSaleSinHeader() {
        requestConSesion();   // sesión sin login

        filter.filter(salida(), next).block();

        assertNull(authorizationEnviado());
    }

    @Test
    void visitanteAnonimoSinSesionNoCreaSesionNiLlevaHeader() {
        MockHttpServletRequest req = new MockHttpServletRequest();   // sin sesión
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));

        filter.filter(salida(), next).block();

        assertNull(authorizationEnviado());
        assertNull(req.getSession(false));
    }

    @Test
    void fueraDeUnaRequestNoFalla() {
        filter.filter(salida(), next).block();   // p. ej. un hilo propio, sin RequestContext

        assertNull(authorizationEnviado());
    }

    @Test
    void noPisaUnAuthorizationQueYaTrae() {
        requestConSesion();
        iniciarSesion("jwt-del-usuario", 900);

        filter.filter(salida("Bearer otro"), next).block();

        assertEquals("Bearer otro", authorizationEnviado());
    }

    @Test
    void renuevaElTokenAntesDeQueVenzaYGuardaElParNuevo() {
        requestConSesion();
        iniciarSesion("jwt-por-vencer", 10);   // vence dentro del margen de 30 s
        String nuevo = JwtTestUtil.jwt("ana", "[\"DONANTE\"]", Instant.now().plusSeconds(900).getEpochSecond());
        when(authApi.refresh("refresh-viejo")).thenReturn(new TokenResponseDTO(nuevo, "refresh-nuevo"));

        filter.filter(salida(), next).block();

        assertEquals("Bearer " + nuevo, authorizationEnviado());
        assertEquals(nuevo, sesion.accessToken());
        assertEquals("refresh-nuevo", sesion.refreshToken());   // el auth rota el refresh: el viejo se descarta
        assertNull(http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void siElRefreshFallaPeroElTokenAunNoVencioSigueConElActual() {
        requestConSesion();
        iniciarSesion("jwt-por-vencer", 10);
        when(authApi.refresh(anyString())).thenThrow(new IllegalStateException("auth caído"));

        filter.filter(salida(), next).block();

        assertEquals("Bearer jwt-por-vencer", authorizationEnviado());
        assertNull(http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void tokenVencidoSinRefreshValidoMarcaLaSesionComoMuertaYNoEnviaElToken() {
        requestConSesion();
        iniciarSesion("jwt-vencido", -5);
        when(authApi.refresh(anyString())).thenThrow(new IllegalStateException("refresh revocado"));

        filter.filter(salida(), next).block();

        assertNull(authorizationEnviado());
        assertEquals(401, http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void unServicioQueResponde401MarcaLaRequest() {
        requestConSesion();
        iniciarSesion("jwt-del-usuario", 900);
        respuestaDelServicio = HttpStatus.UNAUTHORIZED;

        filter.filter(salida(), next).block();

        assertEquals(401, http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void unServicioQueResponde403MarcaLaRequest() {
        requestConSesion();
        iniciarSesion("jwt-del-usuario", 900);
        respuestaDelServicio = HttpStatus.FORBIDDEN;

        filter.filter(salida(), next).block();

        assertEquals(403, http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }

    @Test
    void otrosErroresDelServicioNoSonDeSesion() {
        requestConSesion();
        iniciarSesion("jwt-del-usuario", 900);
        respuestaDelServicio = HttpStatus.NOT_FOUND;

        filter.filter(salida(), next).block();

        assertNull(http.getAttribute(TokenRelayFilter.ATTR_RECHAZO));
    }
}
