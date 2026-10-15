package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.services.DonantePortalService;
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DonanteDonacionesControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonantePortalService portal;

    @Test void muestraCasillasParaVariasSubcategoriasYEstadosReales() throws Exception {
        when(portal.misDonaciones()).thenReturn(List.of(
                fila("Leche", "En traslado"), fila("Fideos", "Entregada")));
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("donante", null,
                        AuthorityUtils.createAuthorityList("ROLE_DONANTE"))));

        var html = mvc.perform(get("/donante/donaciones").session(session)).andExpect(status().isOk())
                .andExpect(model().attribute("estados", new java.util.TreeSet<>(List.of("En traslado", "Entregada"))))
                .andReturn().getResponse().getContentAsString();

        assertEquals(2, html.split("data-filter=\"subcategoria\"", -1).length - 1);
        assertTrue(html.contains("type=\"checkbox\""));
        assertTrue(html.contains("value=\"Leche\""));
        assertTrue(html.contains("value=\"Fideos\""));
        assertTrue(html.contains("data-estado=\"En traslado\""));
        assertTrue(html.contains("data-estado=\"Entregada\""));
    }

    private DonacionFila fila(String subcategoria, String estado) {
        return new DonacionFila("Donante", "Alimentos", subcategoria, "5 u.", "No aplica", "Entidad",
                estado, "chip-route", subcategoria, false, subcategoria, subcategoria, 10L);
    }
}
