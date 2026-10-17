package ar.edu.utn.frba.frontend.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import java.util.List;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
class AltaDonanteFormularioTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonantesApiService donantes;
    @MockitoBean RegistroPublicoService registroPublico;

    @Test void publicoPuedeRegistrarAmbosTiposDesdeFormularioConCsrf() throws Exception {
        for (String tipo : List.of("fisica", "juridica")) {
            var session = new MockHttpSession();
            String html = mvc.perform(get("/registro").session(session)).andExpect(status().isOk())
                    .andExpect(content().string(containsString("Crear mi cuenta de donante")))
                    .andReturn().getResponse().getContentAsString();
            var token = java.util.regex.Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
            org.junit.jupiter.api.Assertions.assertTrue(token.find());
            mvc.perform(post("/registro").session(session).param("_csrf", token.group(1))
                            .param("rol", "donante").param("tipoPersona", tipo))
                    .andExpect(redirectedUrl("/login?registrado"));
        }
        org.mockito.Mockito.verify(registroPublico).registrar(org.mockito.ArgumentMatchers.argThat(f -> "fisica".equals(f.tipoPersona())));
        org.mockito.Mockito.verify(registroPublico).registrar(org.mockito.ArgumentMatchers.argThat(f -> "juridica".equals(f.tipoPersona())));
    }

    @Test void errorConservaDatosPeroNuncaLaPassword() throws Exception {
        org.mockito.Mockito.doThrow(new IllegalArgumentException("Revisá los datos"))
                .when(registroPublico).registrar(org.mockito.ArgumentMatchers.any());
        var session = new MockHttpSession();
        String html = mvc.perform(get("/registro").session(session)).andReturn().getResponse().getContentAsString();
        var token = java.util.regex.Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        org.junit.jupiter.api.Assertions.assertTrue(token.find());
        mvc.perform(post("/registro").session(session).param("_csrf", token.group(1)).param("rol", "donante")
                        .param("tipoPersona", "juridica").param("razonSocial", "Empresa Prueba")
                        .param("password", "ClaveSecreta2026!").param("passwordConfirmacion", "ClaveSecreta2026!"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Empresa Prueba")))
                .andExpect(content().string(containsString("Revisá los datos")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("ClaveSecreta2026!"))));
    }
    @Test void adminVeFormularioConCuentaYCsrf() throws Exception {
        when(donantes.obtenerRubros()).thenReturn(List.of());
        var auth = UsernamePasswordAuthenticationToken.authenticated("admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(auth));
        mvc.perform(get("/admin/donantes/registrar").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("name=\"passwordConfirmacion\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("Crear donante y cuenta")));
    }
}
