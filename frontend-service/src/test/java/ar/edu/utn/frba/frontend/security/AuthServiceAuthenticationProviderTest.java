package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class AuthServiceAuthenticationProviderTest {

    private AuthApiClient authApi;
    private SesionUsuario sesion;
    private AuthServiceAuthenticationProvider provider;

    @BeforeEach
    void setUp() {
        authApi = mock(AuthApiClient.class);
        sesion = new SesionUsuario();
        provider = new AuthServiceAuthenticationProvider(authApi, new JwtPayloadParser(), sesion, new RolesProperties("ENTIDAD"));
    }

    private static String jwt(String rolesJson) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String payload = "{\"sub\":\"ana\",\"roles\":" + rolesJson + ",\"exp\":4102444800}";
        return enc.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + enc.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".firma";
    }

    private static Authentication intento(String user, String pass) {
        return UsernamePasswordAuthenticationToken.unauthenticated(user, pass);
    }

    private static WebClientResponseException http(int status) {
        return WebClientResponseException.create(status, "x", HttpHeaders.EMPTY, new byte[0], null);
    }

    @Test
    void loginValidoDevuelveAuthoritiesConPrefijoYGuardaTokensEnLaSesion() {
        String access = jwt("[\"DONANTE\"]");
        when(authApi.login("ana", "una-clave-larga-123")).thenReturn(new TokenResponseDTO(access, "refresh-1"));

        Authentication auth = provider.authenticate(intento("ana", "una-clave-larga-123"));

        assertTrue(auth.isAuthenticated());
        assertEquals("ana", auth.getName());
        assertEquals("ROLE_DONANTE", auth.getAuthorities().iterator().next().getAuthority());
        assertEquals(access, sesion.accessToken());
        assertEquals("refresh-1", sesion.refreshToken());
    }

    @Test
    void rolDeEntidadSeTomaDeLaConfiguracion() {
        when(authApi.login(anyString(), anyString())).thenReturn(new TokenResponseDTO(jwt("[\"entidad\"]"), "r"));

        Authentication auth = provider.authenticate(intento("hogar", "x"));

        assertEquals("ROLE_ENTIDAD", auth.getAuthorities().iterator().next().getAuthority());
    }

    @Test void variosRolesConservanSoloUnoActivoYLosDisponiblesEnElToken() {
        when(authApi.login(anyString(), anyString())).thenReturn(new TokenResponseDTO(jwt("[\"ENTIDAD\",\"DONANTE\"]"), "r"));
        Authentication auth = provider.authenticate(intento("ana", "x"));
        assertEquals(1, auth.getAuthorities().size());
        assertEquals("ROLE_DONANTE", auth.getAuthorities().iterator().next().getAuthority());
        assertEquals(2, sesion.info().roles().size());
    }

    @Test
    void credencialesInvalidasNoGuardanNada() {
        when(authApi.login(anyString(), anyString())).thenThrow(http(401));

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(intento("ana", "mala")));
        assertFalse(sesion.autenticada());
    }

    @Test
    void rateLimitDelAuthSeTraduceABloqueado() {
        when(authApi.login(anyString(), anyString())).thenThrow(http(429));

        assertThrows(LockedException.class, () -> provider.authenticate(intento("ana", "x")));
    }

    @Test
    void authCaidoSeTraduceAErrorDeServicio() {
        when(authApi.login(anyString(), anyString())).thenThrow(http(503));
        assertThrows(AuthenticationServiceException.class, () -> provider.authenticate(intento("ana", "x")));

        reset(authApi);   // sin esto el segundo when() ejecutaría el stub anterior y tiraría el 503
        when(authApi.login(anyString(), anyString())).thenThrow(new IllegalStateException("timeout"));
        assertThrows(AuthenticationServiceException.class, () -> provider.authenticate(intento("ana", "x")));
    }

    @Test
    void sinRolHabilitadoSeRechazaYNoQuedaSesion() {
        when(authApi.login(anyString(), anyString())).thenReturn(new TokenResponseDTO(jwt("[\"OTRO\"]"), "r"));

        assertThrows(DisabledException.class, () -> provider.authenticate(intento("ana", "x")));
        assertFalse(sesion.autenticada());
    }

    @Test
    void camposVaciosNiSiquieraLlamanAlAuth() {
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(intento("", "x")));
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(intento("ana", "")));
    }
}
