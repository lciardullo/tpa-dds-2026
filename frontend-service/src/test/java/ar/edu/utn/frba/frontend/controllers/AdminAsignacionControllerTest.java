package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.dto.RankingAsignacionDTO;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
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
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminAsignacionControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean AdminDonacionesService donaciones;

    private MockHttpSession session(String rol) {
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return session;
    }

    private String csrf(MockHttpSession session, String path) throws Exception {
        String html = mvc.perform(get(path).session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var match = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(match.find());
        return match.group(1);
    }

    @Test void adminConsultaRankingYConfirmaConSesionYCsrf() throws Exception {
        when(donaciones.filasAdmin()).thenReturn(List.of(new DonacionFila("QA", "Abrigo", "Camperas", "5 u.",
                "No aplica", "—", "En depósito", "chip-route", "qa", true, "Camperas", "Camperas", 71L)));
        when(donaciones.ranking(71L)).thenReturn(new RankingAsignacionDTO("TODOS", List.of(), List.of(), List.of(), List.of()));
        var session = session("ADMIN");
        String token = csrf(session, "/admin/donaciones");
        mvc.perform(get("/admin/donaciones").session(session)).andExpect(content().string(org.hamcrest.Matchers.containsString("data-segmentada-id=\"71\"")));
        mvc.perform(post("/admin/donaciones/segmentadas/71/ranking").session(session).header("X-CSRF-TOKEN", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.algoritmoSolicitado").value("TODOS"));
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session).param("_csrf", token).param("entidadId", "9"))
                .andExpect(redirectedUrl("/admin/donaciones")).andExpect(flash().attribute("mensaje", "Donación asignada correctamente."));
        verify(donaciones).asignar(71L, 9L);
    }

    @Test void noPermiteAsignarSinCsrfNiConRolDonante() throws Exception {
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session("ADMIN")).param("entidadId", "9"))
                .andExpect(redirectedUrl("/403?csrf"));
        var session = new MockHttpSession();
        String token = csrf(session, "/login");
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                session("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        mvc.perform(post("/admin/donaciones/segmentadas/71/ranking").session(session).header("X-CSRF-TOKEN", token))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session).param("_csrf", token).param("entidadId", "9"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(donaciones);
    }
}
