package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.RutaDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminRutasControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean LogisticaApiService logistica;

    MockHttpSession session(String rol) {
        var s = new MockHttpSession();
        s.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return s;
    }

    String pantalla(MockHttpSession s, String estado, String entrega) throws Exception {
        var paradas = List.of(new EntregaDTO(10L, entrega, null, null, null, 20L));
        when(logistica.obtenerRutas()).thenReturn(List.of(new RutaDTO(7L, "Prueba", null, null, paradas, estado, LocalDateTime.now(), null)));
        return mvc.perform(get("/admin/rutas").session(s)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    String csrf(String html) {
        var matcher = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(matcher.find()); return matcher.group(1);
    }

    @Test void pendientePermiteIniciarYEnviaLaRutaCorrecta() throws Exception {
        var s = session("ADMIN"); String html = pantalla(s, "PENDIENTE", "PENDIENTE");
        assertTrue(html.contains("/admin/rutas/7/iniciar"));
        assertFalse(html.contains("/admin/rutas/7/finalizar"));
        mvc.perform(post("/admin/rutas/7/iniciar").session(s).param("_csrf", csrf(html)))
                .andExpect(redirectedUrl("/admin/rutas")).andExpect(flash().attributeExists("mensaje"));
        verify(logistica).iniciarRuta(7L);
    }

    @Test void finalizacionConEntregasActivasQuedaDeshabilitada() throws Exception {
        String html = pantalla(session("ADMIN"), "EN_CURSO", "EN_RUTA");
        assertFalse(html.contains("/admin/rutas/7/iniciar"));
        assertTrue(html.contains("/admin/rutas/7/finalizar"));
        assertTrue(Pattern.compile("<button[^>]*disabled[^>]*>Finalizar ruta</button>").matcher(html).find());
        assertTrue(html.contains("primero deben resolverse todas sus entregas"));
    }

    @Test void entregasResueltasPermitenFinalizar() throws Exception {
        var s = session("ADMIN"); String html = pantalla(s, "EN_CURSO", "ENTREGADA");
        assertFalse(Pattern.compile("<button[^>]*disabled[^>]*>Finalizar ruta</button>").matcher(html).find());
        mvc.perform(post("/admin/rutas/7/finalizar").session(s).param("_csrf", csrf(html)))
                .andExpect(redirectedUrl("/admin/rutas")).andExpect(flash().attributeExists("mensaje"));
        verify(logistica).finalizarRuta(7L);
    }

    @Test void finalizadaNoMuestraAcciones() throws Exception {
        String html = pantalla(session("ADMIN"), "FINALIZADA", "ENTREGADA");
        assertFalse(html.contains("/admin/rutas/7/iniciar"));
        assertFalse(html.contains("/admin/rutas/7/finalizar"));
    }

    @Test void rechazoDelBackendNoMuestraExito() throws Exception {
        var s = session("ADMIN"); String html = pantalla(s, "PENDIENTE", "PENDIENTE");
        doThrow(new IllegalArgumentException("Camión no disponible")).when(logistica).iniciarRuta(7L);
        mvc.perform(post("/admin/rutas/7/iniciar").session(s).param("_csrf", csrf(html)))
                .andExpect(redirectedUrl("/admin/rutas")).andExpect(flash().attribute("error", "Camión no disponible"))
                .andExpect(flash().attributeCount(1));
    }

    @Test void exigeAdministradorYCsrf() throws Exception {
        mvc.perform(post("/admin/rutas/7/iniciar").session(session("ADMIN"))).andExpect(redirectedUrl("/403?csrf"));
        mvc.perform(get("/admin/rutas").session(session("DONANTE"))).andExpect(status().isForbidden());
        verify(logistica, never()).iniciarRuta(any());
    }
}
