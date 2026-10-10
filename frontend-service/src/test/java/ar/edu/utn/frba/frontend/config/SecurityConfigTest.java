package ar.edu.utn.frba.frontend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    void rutasPublicasNoPidenLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/legal")).andExpect(status().isOk());
    }

    @Test
    void rolIncorrectoRecibe403() throws Exception {
        mvc.perform(get("/admin").session(sesionConRol("DONANTE"))).andExpect(status().isForbidden());
        mvc.perform(get("/donante").session(sesionConRol("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(get("/beneficiaria").session(sesionConRol("DONANTE"))).andExpect(status().isForbidden());
        mvc.perform(get("/donantes").session(sesionConRol("DONANTE"))).andExpect(status().isForbidden());
    }

    @Test
    void loginYaAutenticadoRedirigeAlPanelDelRol() throws Exception {
        mvc.perform(get("/login").session(sesionConRol("ADMIN"))).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/login").session(sesionConRol("DONANTE"))).andExpect(redirectedUrl("/donante"));
        mvc.perform(get("/login").session(sesionConRol("ENTIDAD"))).andExpect(redirectedUrl("/beneficiaria"));
    }

    @Test
    void logoutSoloPorPostEInvalidaLaSesion() throws Exception {
        MockHttpSession session = sesionConRol("DONANTE");

        mvc.perform(get("/logout").session(session));   // un GET no es el logout: la sesión sigue viva
        org.junit.jupiter.api.Assertions.assertFalse(session.isInvalid());

        mvc.perform(post("/logout").session(session)).andExpect(redirectedUrl("/login?salio"));
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }
}
