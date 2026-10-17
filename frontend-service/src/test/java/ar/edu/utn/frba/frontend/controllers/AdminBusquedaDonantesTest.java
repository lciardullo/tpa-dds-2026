package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminBusquedaDonantesTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonantesApiService api;
    MockHttpSession session(String rol) {
        var s = new MockHttpSession();
        s.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null, AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return s;
    }

    @Test void abrirFormularioNoDescargaElListadoCompleto() throws Exception {
        mvc.perform(get("/admin/donaciones/nueva").session(session("ADMIN"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Buscar donante")))
                .andExpect(content().string(not(containsString("<select id=\"buscar-donante\""))))
                .andExpect(content().string(containsString("id=\"coincidencias-donantes\"")));
        verify(api, never()).obtenerPersonas();
        verify(api, never()).obtenerPersonasJuridicas();
    }

    @Test void buscaSoloLoSolicitadoYDevuelveIdentificadorSeleccionable() throws Exception {
        var id = UUID.randomUUID();
        when(api.buscarDonantes("30123")).thenReturn(List.of(new DonanteOpcion(id, "Ana Pérez · DNI 30123456", "30123456")));
        mvc.perform(get("/admin/donaciones/buscar-donantes").session(session("ADMIN")).param("consulta", "30123"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].dni").value("30123456"));
        verify(api).buscarDonantes("30123");
        verify(api, never()).obtenerPersonas();
    }

    @Test void busquedaCortaNoConsultaAlBackendYNoExponeDatosAOtrosRoles() throws Exception {
        mvc.perform(get("/admin/donaciones/buscar-donantes").session(session("ADMIN")).param("consulta", "30"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/admin/donaciones/buscar-donantes").session(session("DONANTE")).param("consulta", "30123"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(api);
    }

    @Test void caidaDelServicioNoSeMuestraComoBusquedaSinCoincidencias() throws Exception {
        when(api.buscarDonantes("30123")).thenThrow(new IllegalStateException("Sin conexión"));
        mvc.perform(get("/admin/donaciones/buscar-donantes").session(session("ADMIN")).param("consulta", "30123"))
                .andExpect(status().isBadGateway()).andExpect(jsonPath("$.mensaje").exists());
    }
}
