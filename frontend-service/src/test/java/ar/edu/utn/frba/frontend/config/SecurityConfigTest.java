package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.dto.PortalVistas.NecesidadVista;
import ar.edu.utn.frba.frontend.services.BeneficiariaPortalService;
import org.junit.jupiter.api.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba las reglas de rutas por rol sin levantar el auth-service: se arma la sesión ya autenticada
// y se pega contra las rutas protegidas. Los controllers no llegan a llamar a ningún backend porque
// estos casos se resuelven en el filtro (redirect o 403) antes de entrar al controller.
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private ar.edu.utn.frba.frontend.services.AuthApiClient authApi;
    @MockitoSpyBean
    private BeneficiariaPortalService portal;

    private static MockHttpSession sesionConRol(String rol) {
        SecurityContext ctx = new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated(
                "usuario", null, java.util.List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, ctx);
        return session;
    }

    @Test
    void anonimoEnRutaProtegidaVaAlLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/donante")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/beneficiaria/necesidades")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void eliminarNecesidadDesdeElFormularioRequiereCsrf() throws Exception {
        var necesidad = new NecesidadVista(33L, "Arroz", "Alimentos", "5", "Extraordinaria", false,
                "0", "5", 0, "Abierta", "", "");
        org.mockito.Mockito.doReturn(java.util.List.of(necesidad)).when(portal).necesidades();
        org.mockito.Mockito.doReturn(java.util.List.of()).when(portal).categorias();
        org.mockito.Mockito.doNothing().when(portal).eliminarNecesidad(33L);
        var session = sesionConRolYCsrf("ENTIDAD");
        String ruta = "/beneficiaria/necesidades/33/eliminar";

        String html = mvc.perform(get("/beneficiaria/necesidades").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"" + ruta + "\"")))
                .andExpect(content().string(containsString("data-confirm-delete=\"Arroz\"")))
                .andReturn().getResponse().getContentAsString();
        Matcher token = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(token.find());

        mvc.perform(post(ruta).session(session)).andExpect(redirectedUrl("/403?csrf"));
        org.mockito.Mockito.verify(portal, org.mockito.Mockito.never()).eliminarNecesidad(33L);
        mvc.perform(post(ruta).session(session).param("_csrf", token.group(1)))
                .andExpect(redirectedUrl("/beneficiaria/necesidades"));
        org.mockito.Mockito.verify(portal).eliminarNecesidad(33L);
    }

    @Test
    void enlaceDelMailAbreElMapaDelRolSinExponerElEndpointInterno() throws Exception {
        mvc.perform(get("/rutas/10/seguimiento")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/rutas/10/seguimiento").session(sesionConRol("DONANTE")))
                .andExpect(redirectedUrl("/donante/mapa"));
        mvc.perform(get("/rutas/10/seguimiento").session(sesionConRol("ENTIDAD")))
                .andExpect(redirectedUrl("/beneficiaria/mapa"));
        mvc.perform(get("/rutas/10/seguimiento").session(sesionConRol("ADMIN")))
                .andExpect(redirectedUrl("/admin/mapa"));
        mvc.perform(get("/rutas/10/seguimiento").session(sesionConRol("OTRO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void despuesDelLoginRetomaElSeguimientoSolicitadoDesdeElMail() throws Exception {
        var encoder = java.util.Base64.getUrlEncoder().withoutPadding();
        String access = encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) + "."
                + encoder.encodeToString("{\"sub\":\"qa-donante\",\"roles\":[\"DONANTE\"],\"exp\":4102444800}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) + ".firma";
        org.mockito.Mockito.when(authApi.login("qa-donante", "clave-prueba"))
                .thenReturn(new ar.edu.utn.frba.frontend.dto.TokenResponseDTO(access, "refresh-prueba"));
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/rutas/10/seguimiento").session(session)).andExpect(redirectedUrl("/login"));
        String token = tokenRenderizado(session);
        mvc.perform(post("/login").session(session).param("username", "qa-donante")
                        .param("password", "clave-prueba").param("_csrf", token))
                .andExpect(redirectedUrl("/rutas/10/seguimiento"));
        mvc.perform(get("/rutas/10/seguimiento").session(session)).andExpect(redirectedUrl("/donante/mapa"));
    }

    @Test
    void rutasPublicasNoPidenLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/legal")).andExpect(status().isOk());
    }

    @Test
    void registroPublicoAdmiteAmbosTiposYExigeCsrf() throws Exception {
        mvc.perform(get("/registro")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Persona humana")))
                .andExpect(content().string(containsString("Persona jurídica")))
                .andExpect(content().string(containsString("action=\"/registro\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(post("/registro")).andExpect(redirectedUrl("/login?expirada"));
    }

    @Test
    void rolIncorrectoRecibe403() throws Exception {
        mvc.perform(get("/admin/mapa/ubicaciones")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/mapa/ubicaciones").session(sesionConRol("DONANTE"))).andExpect(status().isNotFound());
        mvc.perform(get("/donante/mapa/ubicaciones")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/beneficiaria/mapa/ubicaciones")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/donante/mapa/ubicaciones").session(sesionConRol("ENTIDAD"))).andExpect(status().isForbidden());
        mvc.perform(get("/beneficiaria/mapa/ubicaciones").session(sesionConRol("DONANTE"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin").session(sesionConRol("DONANTE"))).andExpect(status().isNotFound());
        mvc.perform(get("/donante").session(sesionConRol("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(get("/beneficiaria").session(sesionConRol("DONANTE"))).andExpect(status().isForbidden());
        mvc.perform(get("/donantes").session(sesionConRol("DONANTE"))).andExpect(status().isNotFound());
    }

    @Test
    void administracionOcultaParaDonanteSinPerderSuSesion() throws Exception {
        var session = new MockHttpSession();
        String token = tokenRenderizado(session);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                sesionConRol("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        for (String ruta : java.util.List.of("/admin", "/admin/camiones", "/admin/no-existe", "/donantes")) {
            mvc.perform(get(ruta).session(session)).andExpect(status().isNotFound())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl("/404"));
        }
        mvc.perform(get("/404").session(session)).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Página no encontrada")))
                .andExpect(content().string(containsString("href=\"/donante\"")));
        mvc.perform(post("/admin/camiones").session(session).param("_csrf", token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/login").session(session)).andExpect(redirectedUrl("/donante"));
    }

    @Test
    void loginYaAutenticadoRedirigeAlPanelDelRol() throws Exception {
        mvc.perform(get("/login").session(sesionConRol("ADMIN"))).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/login").session(sesionConRol("DONANTE"))).andExpect(redirectedUrl("/donante"));
        mvc.perform(get("/login").session(sesionConRol("ENTIDAD"))).andExpect(redirectedUrl("/beneficiaria"));
    }

    private static final String ATTR_CSRF = HttpSessionCsrfTokenRepository.class.getName() + ".CSRF_TOKEN";

    // Sesión con login y con un token CSRF ya emitido, como la que tendría el browser tras abrir una página.
    private static MockHttpSession sesionConRolYCsrf(String rol) {
        MockHttpSession session = sesionConRol(rol);
        session.setAttribute(ATTR_CSRF, new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token-valido"));
        return session;
    }

    // Lo que hace el browser: abre una página con formulario y reenvía el _csrf que Thymeleaf renderizó.
    // (Spring envía el token enmascarado, por eso no alcanza con mandar el valor guardado en la sesión.)
    private String tokenRenderizado(MockHttpSession session) throws Exception {
        String html = mvc.perform(get("/login").session(session)).andReturn().getResponse().getContentAsString();
        Matcher m = Pattern.compile("name=\"_csrf\"\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(m.find(), "el formulario de login no trae el _csrf");
        return m.group(1);
    }

    @Test
    void logoutSoloPorPostConTokenEInvalidaLaSesion() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(ATTR_CSRF, new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token-valido"));
        String token = tokenRenderizado(session);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                sesionConRol("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));

        mvc.perform(get("/logout").session(session));   // un GET no es el logout: la sesión sigue viva
        assertFalse(session.isInvalid());

        mvc.perform(post("/logout").session(session).param("_csrf", token)).andExpect(redirectedUrl("/login?salio"));
        assertTrue(session.isInvalid());
    }

    @Test
    void postSinTokenCsrfLogueadoVaALaPaginaDeFormularioVencido() throws Exception {
        MockHttpSession session = sesionConRolYCsrf("ADMIN");

        mvc.perform(post("/admin/camiones").session(session)).andExpect(redirectedUrl("/403?csrf"));
        mvc.perform(post("/admin/camiones").session(session).param("_csrf", "otro-token")).andExpect(redirectedUrl("/403?csrf"));
        assertFalse(session.isInvalid());   // no se pierde la sesión por un token malo
    }

    @Test
    void reenviarLoginViejoConSesionActivaVuelveAlPanelSinCambiarDeCuenta() throws Exception {
        MockHttpSession session = sesionConRolYCsrf("ADMIN");
        mvc.perform(post("/login").session(session).param("_csrf", "token-del-formulario-anterior")
                        .param("username", "otra-cuenta").param("password", "otra-clave"))
                .andExpect(redirectedUrl("/admin"));
        assertFalse(session.isInvalid());
        org.mockito.Mockito.verifyNoInteractions(authApi);
    }

    @Test
    void loginAdminConTokenValidoYReenvioDelMismoFormularioNoTerminaEn403() throws Exception {
        var encoder = java.util.Base64.getUrlEncoder().withoutPadding();
        String access = encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) + "."
                + encoder.encodeToString("{\"sub\":\"qa-admin\",\"roles\":[\"ADMIN\"],\"exp\":4102444800}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) + ".firma";
        org.mockito.Mockito.when(authApi.login("qa-admin", "clave-prueba"))
                .thenReturn(new ar.edu.utn.frba.frontend.dto.TokenResponseDTO(access, "refresh-prueba"));
        MockHttpSession session = new MockHttpSession();
        String token = tokenRenderizado(session);
        mvc.perform(post("/login").session(session).param("username", "qa-admin").param("password", "clave-prueba").param("_csrf", token))
                .andExpect(redirectedUrl("/admin"));
        mvc.perform(post("/login").session(session).param("username", "qa-admin").param("password", "clave-prueba").param("_csrf", token))
                .andExpect(redirectedUrl("/admin"));
        org.mockito.Mockito.verify(authApi).login("qa-admin", "clave-prueba");
        SecurityContext contexto = (SecurityContext) session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        org.junit.jupiter.api.Assertions.assertEquals("qa-admin", contexto.getAuthentication().getName());
    }

    @Test
    void postSinSesionVaAlLoginConAvisoDeVencida() throws Exception {
        mvc.perform(post("/registro")).andExpect(redirectedUrl("/login?expirada"));
        mvc.perform(post("/login").param("username", "x").param("password", "y")).andExpect(redirectedUrl("/login?expirada"));
    }

    @Test
    void elFormularioDeLoginTraeElTokenCsrf() throws Exception {
        String html = mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("/registro"));
        assertTrue(html.contains("Registrate como donante"));
    }

    @Test
    void laPaginaDeFormularioVencidoNoDiceQueFaltanPermisos() throws Exception {
        mvc.perform(get("/403").param("csrf", "").session(sesionConRol("DONANTE")))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("El formulario venció")));
    }

    // sec:authorize en el sidebar: cada rol ve solo su menú (los servicios del back no están levantados en el test;
    // las pantallas toleran eso, así que se renderiza igual).
    @Test
    void elSidebarMuestraSoloElMenuDelRol() throws Exception {
        String admin = mvc.perform(get("/admin").session(sesionConRol("ADMIN"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(admin.contains("/admin/camiones"));
        assertFalse(admin.contains("/donante/incentivos"));
        assertFalse(admin.contains("/beneficiaria/necesidades"));

        String donante = mvc.perform(get("/donante").session(sesionConRol("DONANTE"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(donante.contains("/donante/incentivos"));
        assertFalse(donante.contains("/admin/camiones"));

        String entidad = mvc.perform(get("/beneficiaria").session(sesionConRol("ENTIDAD"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(entidad.contains("/beneficiaria/necesidades"));
        assertFalse(entidad.contains("/admin/camiones"));
    }
}
