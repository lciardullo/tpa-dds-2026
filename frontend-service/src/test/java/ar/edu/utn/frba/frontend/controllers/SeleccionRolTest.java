package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.*;
import ar.edu.utn.frba.frontend.services.imagenes.FotoPerfilService;
import ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class SeleccionRolTest {
    @Autowired MockMvc mvc;
    @MockitoBean AuthApiClient auth;
    @MockitoBean DonantesApiService donantes;
    @MockitoBean IncentivosApiService incentivos;
    @MockitoBean NotificacionesVistaService notificaciones;
    @MockitoBean DonantePortalService donante;
    @MockitoBean BeneficiariaPortalService entidad;
    @MockitoBean FotoPerfilService foto;
    @MockitoBean FotosEntregasService fotos;

    private MockHttpSession login(List<String> roles) throws Exception {
        var session = new MockHttpSession();
        when(donante.notificaciones(0)).thenReturn(ar.edu.utn.frba.frontend.dto.Pagina.vacia(0));
        when(entidad.notificaciones(0)).thenReturn(ar.edu.utn.frba.frontend.dto.Pagina.vacia(0));
        String csrf = csrf(mvc.perform(get("/login").session(session)).andReturn().getResponse().getContentAsString());
        String payload = "{\"sub\":\"cuenta@example.com\",\"roles\":[" + roles.stream().map(r -> "\"" + r + "\"").collect(java.util.stream.Collectors.joining(",")) + "],\"exp\":4102444800}";
        var enc = Base64.getUrlEncoder().withoutPadding();
        String jwt = enc.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "." + enc.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".firma";
        when(auth.login(anyString(), anyString())).thenReturn(new TokenResponseDTO(jwt, "refresh-prueba"));
        mvc.perform(post("/login").session(session).param("username", "cuenta@example.com")
                .param("password", "ClavePrueba2026!").param("_csrf", csrf)).andExpect(status().is3xxRedirection());
        return session;
    }

    @Test void cambiaPerfilPermisosYMenuSinConservarElIdDelOtroRol() throws Exception {
        UUID id = UUID.randomUUID();
        when(donantes.perfilPortal("donante", "cuenta@example.com")).thenReturn(
                new DonantesApiService.PerfilPortal(id.toString(), "Ana Donante", "cuenta@example.com", "12345678", null));
        when(donantes.perfilPortal("entidad", "cuenta@example.com")).thenReturn(
                new DonantesApiService.PerfilPortal("41", "Entidad Compartida", "cuenta@example.com", null, null));
        var session = login(List.of("ENTIDAD", "DONANTE"));
        var inicial = mvc.perform(get("/donante/notificaciones").session(session)).andExpect(status().isOk()).andReturn();
        assertEquals(id.toString(), ((UsuarioActualDTO) inicial.getModelAndView().getModel().get("usuario")).id());
        String html = inicial.getResponse().getContentAsString();
        assertTrue(html.contains("Operar como"));
        String preview = System.getenv("UI_PREVIEW_DIR");
        if (preview != null) java.nio.file.Files.writeString(java.nio.file.Path.of(preview, "seleccion-rol.html"), html);
        mvc.perform(get("/beneficiaria/notificaciones").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/perfil/rol").session(session).param("rol", "ENTIDAD").param("_csrf", csrf(html)))
                .andExpect(redirectedUrl("/beneficiaria"));
        var posterior = mvc.perform(get("/beneficiaria/notificaciones").session(session)).andExpect(status().isOk()).andReturn();
        var usuario = (UsuarioActualDTO) posterior.getModelAndView().getModel().get("usuario");
        assertEquals("41", usuario.id()); assertEquals("BENEFICIARIA", usuario.rol());
        assertEquals("Entidad Compartida", usuario.nombre());
        mvc.perform(get("/donante/notificaciones").session(session)).andExpect(status().isForbidden());
        String csrfActual = csrf(posterior.getResponse().getContentAsString());
        mvc.perform(post("/perfil/rol").session(session).param("rol", "ADMIN").param("_csrf", csrfActual)).andExpect(status().isForbidden());
        mvc.perform(post("/perfil/rol").session(session).param("rol", "DONANTE")).andExpect(redirectedUrl("/403?csrf"));
        var sinCsrf = (SecurityContext) session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertEquals("ROLE_ENTIDAD", sinCsrf.getAuthentication().getAuthorities().iterator().next().getAuthority());
        mvc.perform(post("/perfil/rol").session(session).param("rol", "DONANTE").param("_csrf", csrfActual)).andExpect(redirectedUrl("/donante"));
        mvc.perform(post("/beneficiaria/confirmar/1/2").session(session).param("_csrf", csrfActual)).andExpect(status().isForbidden());
        verify(entidad, never()).confirmarRecepcion(any(), any(), any(), anyBoolean());
        var context = (SecurityContext) session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertEquals(1, context.getAuthentication().getAuthorities().size());
    }

    @Test void unSoloRolNoPuedeInventarOtro() throws Exception {
        var session = login(List.of("DONANTE"));
        String html = mvc.perform(get("/donante/notificaciones").session(session)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(html.contains("Operar como"));
        mvc.perform(post("/perfil/rol").session(session).param("rol", "ENTIDAD").param("_csrf", csrf(html))).andExpect(status().isForbidden());
    }

    private static String csrf(String html) {
        var m = java.util.regex.Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(m.find()); return m.group(1);
    }
}
