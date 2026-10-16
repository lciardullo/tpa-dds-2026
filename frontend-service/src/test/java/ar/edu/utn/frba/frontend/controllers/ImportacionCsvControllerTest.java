package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ImportacionCsvControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonantesApiService donantes;
    @MockitoBean AuthDonantesApiService auth;

    private MockHttpSession sesion(String rol) {
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("admin", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return session;
    }
    private String token(MockHttpSession sesion) throws Exception {
        var html = mvc.perform(get("/admin/importar-csv").session(sesion)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("multipart/form-data")); assertFalse(html.contains("Simulación"));
        var matcher = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(matcher.find()); return matcher.group(1);
    }
    private MockMultipartFile archivo() {
        return new MockMultipartFile("archivo", "prueba.csv", "text/csv", ("TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\n"
                + "HUMANA,DNI,123,Ana,ana@example.com,\n").getBytes(StandardCharsets.UTF_8));
    }

    @Test void cargaProcesaYDescargaDesdeLaSesionAdministradora() throws Exception {
        var sesion = sesion("ADMIN"); String token = token(sesion);
        mvc.perform(get("/admin/importar-csv/estado").session(sesion)).andExpect(status().isNoContent());
        when(auth.validarImportacionLote(anyList())).thenReturn(java.util.Map.of());
        when(donantes.importarLote(anyList())).thenReturn(java.util.List.of(new DonantesApiService.ImportacionLoteResultado("ana@example.com", UUID.randomUUID(), true, null)));
        when(auth.importarLote(anyList())).thenAnswer(i -> ((java.util.List<AuthDonantesApiService.Solicitud>) i.getArgument(0)).stream()
                .map(s -> new AuthDonantesApiService.ImportacionFilaResultado(s.solicitudId(), true, null)).toList());
        String json = mvc.perform(multipart("/admin/importar-csv").file(archivo()).session(sesion).header("X-CSRF-TOKEN", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andReturn().getResponse().getContentAsString();
        var matcher = Pattern.compile("\"id\":\"([^\"]+)\"").matcher(json); assertTrue(matcher.find());
        String ruta = "/admin/importar-csv/" + matcher.group(1);
        mvc.perform(post(ruta + "/continuar").session(sesion).header("X-CSRF-TOKEN", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cuentasCreadas").value(1))
                .andExpect(jsonPath("$.finalizada").value(true)).andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(get(ruta + "/credenciales").session(sesion)).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"credenciales-donantes.csv\""))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ana@example.com")));
        mvc.perform(get(ruta + "/credenciales").session(sesion("ADMIN"))).andExpect(status().isBadRequest());
    }
    @Test void exigeRolAdminYCsrfParaLaImportacion() throws Exception {
        mvc.perform(get("/admin/importar-csv")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/importar-csv").session(sesion("DONANTE"))).andExpect(status().isForbidden());
        mvc.perform(multipart("/admin/importar-csv").file(archivo()).session(sesion("ADMIN")))
                .andExpect(redirectedUrl("/403?csrf"));
        verifyNoInteractions(donantes, auth);
    }
}
