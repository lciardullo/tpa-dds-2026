package ar.edu.utn.frba.frontend.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.Cookie;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SesionUsuarioTest {

    @Autowired
    private ServerProperties serverProperties;

    @Test
    void cookieDeSesionTieneNombrePropioYFlagsDeSeguridad() {
        Cookie cookie = serverProperties.getServlet().getSession().getCookie();

        assertEquals("DONATRACK_FRONT_SID", cookie.getName());
        assertTrue(cookie.getHttpOnly());
        assertEquals(Cookie.SameSite.LAX, cookie.getSameSite());
        assertEquals(Duration.ofMinutes(30), serverProperties.getServlet().getSession().getTimeout());
    }

    @Test
    void guardaYLimpiaLosTokens() {
        SesionUsuario sesion = new SesionUsuario();
        assertFalse(sesion.autenticada());

        sesion.iniciar("acc", "ref", new TokenInfo("ana", List.of("DONANTE"), Instant.now().plusSeconds(900)));
        assertTrue(sesion.autenticada());
        assertEquals("acc", sesion.accessToken());

        sesion.limpiar();
        assertFalse(sesion.autenticada());
    }
}