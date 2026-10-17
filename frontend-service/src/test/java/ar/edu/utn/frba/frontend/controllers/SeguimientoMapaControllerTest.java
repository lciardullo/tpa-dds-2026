package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.CamionFila;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.services.*;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SeguimientoMapaControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonantePortalService donante;
    @MockitoBean BeneficiariaPortalService entidad;
    @MockitoBean UsuarioSesionService usuarios;
    @MockitoBean AdminLogisticaService admin;
    @MockitoBean ar.edu.utn.frba.frontend.services.admin.AdminMapaService mapa;
    @MockitoBean LogisticaApiService logistica;

    private MockHttpSession sesion(String rol) {
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return session;
    }

    @Test void cadaEndpointConsultaSuPortalYEvitaCachearCoordenadas() throws Exception {
        when(donante.enCaminoActualizado()).thenReturn(List.of(new EnCamino(1L, 2L, "ABC123", "Chofer",
                "Abrigos", "Entidad", "Donante", "hace 0 min", -34.6, -58.4)));
        when(entidad.enCaminoActualizado()).thenReturn(List.of());
        mvc.perform(get("/donante/mapa/ubicaciones").session(sesion("DONANTE")))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$[0].lat").value(-34.6)).andExpect(jsonPath("$[0].entregaId").value(2));
        mvc.perform(get("/beneficiaria/mapa/ubicaciones").session(sesion("ENTIDAD")))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(donante).enCaminoActualizado();
        verify(entidad).enCaminoActualizado();
    }

    @Test void paginaDeCamionesPermiteGuardarElIdentificadorConCsrf() throws Exception {
        when(usuarios.actual()).thenReturn(new ar.edu.utn.frba.frontend.dto.UsuarioActualDTO(
                "Admin", "AD", "ADMIN", "Administrador", "/admin", java.util.Map.of(), null, 0, "1"));
        when(admin.camiones()).thenReturn(List.of(new CamionFila(7L, "ABC123", 20, 3, 1000,
                "Chofer", "—", "Disponible", "abc123", "123456")));
        var session = sesion("ADMIN");
        var html = mvc.perform(get("/admin/camiones").session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("123456"));
        assertTrue(html.contains("/admin/camiones/7/gps"));
        var matcher = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(matcher.find());
        mvc.perform(post("/admin/camiones/7/gps").session(session).param("_csrf", matcher.group(1))
                .param("identificadorGps", "654321")).andExpect(redirectedUrl("/admin/camiones"));
        verify(logistica).vincularGps(7L, "654321");
    }

    @Test void mapaAdminExponeUbicacionesActualizadasSinCache() throws Exception {
        when(mapa.camionesActualizados()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.services.admin.AdminMapaService.CamionPin(-34.6, -58.4, "ABC123", "hace 0 min", 7L)));
        mvc.perform(get("/admin/mapa/ubicaciones").session(sesion("ADMIN")))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$[0].camionId").value(7)).andExpect(jsonPath("$[0].lat").value(-34.6));
        verify(mapa).camionesActualizados();
    }
}
