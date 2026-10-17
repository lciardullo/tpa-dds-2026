package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.RankingDTO;
import ar.edu.utn.frba.frontend.services.IncentivosApiService;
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
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
class AdminRankingControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean IncentivosApiService incentivos;

    MockHttpSession session(String rol) {
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return session;
    }

    String csrf(MockHttpSession session) throws Exception {
        String html = mvc.perform(get("/admin/ranking").session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var match = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(match.find());
        return match.group(1);
    }

    @Test void muestraAmbasAccionesAunqueElMensualYaExistaYElHistoricoAcumulado() throws Exception {
        var posicion = new RankingDTO.PosicionRankingDTO(UUID.randomUUID(), "Donante de prueba", 1, 5, "SOSTENEDOR");
        when(incentivos.obtenerRankingMensual(2026, 9)).thenReturn(new RankingDTO(1L, 2026, 9, List.of(posicion)));
        when(incentivos.obtenerRankingHistorico()).thenReturn(new RankingDTO(2L, 0, 0, List.of(posicion)));
        mvc.perform(get("/admin/ranking").param("mes", "2026-09").session(session("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Generar ranking mensual de")))
                .andExpect(content().string(containsString("Generar ranking histórico")))
                .andExpect(content().string(containsString("Ranking histórico acumulado")))
                .andExpect(content().string(containsString("Donante de prueba")));
    }

    @Test void generaMensualDelMesElegidoEHistoricoConCsrf() throws Exception {
        var session = session("ADMIN"); String token = csrf(session);
        mvc.perform(post("/admin/ranking/generar").session(session).param("_csrf", token).param("mes", "2026-09"))
                .andExpect(redirectedUrl("/admin/ranking?mes=2026-09"))
                .andExpect(flash().attribute("mensaje", "Ranking de Septiembre 2026 generado."));
        verify(incentivos).generarRankingMensual(2026, 9);
        mvc.perform(post("/admin/ranking/generar-historico").session(session).param("_csrf", token).param("mes", "2026-09"))
                .andExpect(redirectedUrl("/admin/ranking?mes=2026-09#panel-historico"))
                .andExpect(flash().attribute("mensaje", "Ranking histórico generado."));
        verify(incentivos).generarRankingHistorico();
    }

    @Test void noAnunciaExitoSiIncentivosRechazaLaGeneracion() throws Exception {
        doThrow(new IllegalArgumentException("No se pudo calcular el ranking.")).when(incentivos).generarRankingHistorico();
        var session = session("ADMIN"); String token = csrf(session);
        mvc.perform(post("/admin/ranking/generar-historico").session(session).param("_csrf", token).param("mes", "2026-09"))
                .andExpect(flash().attribute("error", "No se pudo calcular el ranking."))
                .andExpect(flash().attributeCount(1));
    }

    @Test void requiereAdministradorYCsrfParaAmbasAcciones() throws Exception {
        var session = session("ADMIN"); String token = csrf(session);
        clearInvocations(incentivos);
        for (String path : List.of("/admin/ranking/generar", "/admin/ranking/generar-historico")) {
            mvc.perform(post(path).session(session)).andExpect(redirectedUrl("/403?csrf"));
        }
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                session("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        for (String path : List.of("/admin/ranking/generar", "/admin/ranking/generar-historico")) {
            mvc.perform(post(path).session(session).param("_csrf", token)).andExpect(status().isForbidden());
        }
        verifyNoMoreInteractions(incentivos);
    }
}
