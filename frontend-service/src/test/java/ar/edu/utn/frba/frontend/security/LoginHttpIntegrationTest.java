package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.Kpis;
import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
import ar.edu.utn.frba.frontend.services.admin.AdminRankingService;
import ar.edu.utn.frba.frontend.services.imagenes.FotoPerfilService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginHttpIntegrationTest {
    @LocalServerPort int port;
    @MockitoBean AuthApiClient authApi;
    @MockitoBean UsuarioSesionService usuarios;
    @MockitoBean FotoPerfilService fotos;
    @MockitoBean AdminLogisticaService logistica;
    @MockitoBean AdminRankingService ranking;
    @MockitoBean ar.edu.utn.frba.frontend.services.LogisticaApiService logisticaApi;
    final HttpClient browser = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
            .followRedirects(HttpClient.Redirect.NEVER).build();

    HttpResponse<String> get(String path) throws Exception {
        return browser.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    HttpResponse<String> post(String path, Map<String, String> values) throws Exception {
        String body = values.entrySet().stream().map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8)).collect(Collectors.joining("&"));
        return browser.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    String token(HttpResponse<String> response) {
        assertEquals(200, response.statusCode());
        var match = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(response.body());
        assertTrue(match.find()); return match.group(1);
    }

    @Test void recursosDeAvisosEstanDisponiblesSinIniciarSesion() throws Exception {
        var js = get("/js/toasts.js");
        assertEquals(200, js.statusCode());
        assertTrue(js.body().contains("window.showToast"));
        var css = get("/css/toasts.css");
        assertEquals(200, css.statusCode());
        assertTrue(css.body().contains(".toast-region"));
    }

    void redirected(HttpResponse<String> response, String destination) {
        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("Location").orElseThrow().endsWith(destination));
    }

    @Test void cambioPasswordPublicoConCsrfYMensajeDeExito() throws Exception {
        assertTrue(get("/login").body().contains("href=\"/cambiar-password\""));
        var pagina = get("/cambiar-password");
        String csrf = token(pagina);
        for (String field : new String[]{"email", "passwordActual", "passwordNueva", "confirmacion"}) {
            assertTrue(pagina.body().contains("name=\"" + field + "\""));
        }
        var form = new ar.edu.utn.frba.frontend.dto.CambioPasswordForm("persona@correo.com", "ActualSegura123", "NuevaSegura123", "NuevaSegura123");
        redirected(post("/cambiar-password", Map.of("email", form.email())), "/login?expirada");
        verify(authApi, never()).cambiarPassword(any());
        redirected(post("/cambiar-password", Map.of("email", form.email(), "passwordActual", form.passwordActual(),
                "passwordNueva", form.passwordNueva(), "confirmacion", form.confirmacion(), "_csrf", csrf)), "/login?passwordActualizada");
        verify(authApi).cambiarPassword(form);
        assertTrue(get("/login?passwordActualizada").body().contains("Contraseña actualizada correctamente"));
    }

    @Test void errorDeCambioConservaSoloElMail() throws Exception {
        doThrow(org.springframework.web.reactive.function.client.WebClientResponseException.create(401, "Unauthorized", null, null, null))
                .when(authApi).cambiarPassword(any());
        String csrf = token(get("/cambiar-password"));
        var result = post("/cambiar-password", Map.of("email", "persona@correo.com", "passwordActual", "SecretoActual123",
                "passwordNueva", "SecretoNuevo456", "confirmacion", "SecretoNuevo456", "_csrf", csrf));
        assertEquals(200, result.statusCode());
        assertTrue(result.body().contains("Correo o contraseña actual incorrectos."));
        assertTrue(result.body().contains("value=\"persona@correo.com\""));
        assertFalse(result.body().contains("SecretoActual123"));
        assertFalse(result.body().contains("SecretoNuevo456"));
    }

    @Test void muestraElMotivoDeValidacionDelServicio() throws Exception {
        String mensaje = "La nueva contraseña y su confirmación no coinciden.";
        doThrow(org.springframework.web.reactive.function.client.WebClientResponseException.create(400, "Bad Request", null,
                ("{\"mensaje\":\"" + mensaje + "\"}").getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8))
                .when(authApi).cambiarPassword(any());
        String csrf = token(get("/cambiar-password"));
        var result = post("/cambiar-password", Map.of("email", "persona@correo.com", "passwordActual", "SecretoActual123",
                "passwordNueva", "SecretoNuevo456", "confirmacion", "OtraClave456", "_csrf", csrf));
        assertEquals(200, result.statusCode());
        assertTrue(result.body().contains(mensaje));
    }

    @Test void dosCiclosDeLoginReenvioYLogoutConCookiesRealesSinModificarCuentas() throws Exception {
        var encoder = Base64.getUrlEncoder().withoutPadding();
        String access = encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + encoder.encodeToString("{\"sub\":\"qa-admin\",\"roles\":[\"ADMIN\"],\"exp\":4102444800}".getBytes(StandardCharsets.UTF_8)) + ".firma";
        when(authApi.login("qa-admin", "clave-prueba")).thenReturn(new TokenResponseDTO(access, "refresh-prueba"));
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("QA", "QA", "ADMIN", "Administración", "/admin", Map.of(), null, 0, null));
        when(logistica.kpis()).thenReturn(new Kpis("0", "0", "", "0", "", "0"));
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            String csrf = token(get("/login"));
            var form = Map.of("username", "qa-admin", "password", "clave-prueba", "_csrf", csrf);
            redirected(post("/login", form), "/admin");
            redirected(post("/login", form), "/admin");
            String actual = token(get("/admin"));
            var choferes = get("/admin/choferes");
            assertEquals(200, choferes.statusCode());
            assertTrue(choferes.body().contains("data-open-modal=\"modal-chofer\""));
            assertTrue(choferes.body().contains("id=\"form-chofer\""));
            assertTrue(choferes.body().contains("aria-labelledby=\"modal-chofer-title\""));
            redirected(post("/admin/ranking/generar-historico", Map.of()), "/403?csrf");
            redirected(post("/logout", Map.of("_csrf", actual)), "/login?salio");
        }
        verify(authApi, times(2)).login("qa-admin", "clave-prueba");
        verify(authApi, times(2)).logout("refresh-prueba");
        verify(ranking, never()).generarHistorico();
    }
}
