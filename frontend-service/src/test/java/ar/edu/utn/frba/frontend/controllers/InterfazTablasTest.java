package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.services.*;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService;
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
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class InterfazTablasTest {
    @Autowired MockMvc mvc;
    @MockitoBean AdminDonacionesService donaciones;
    @MockitoBean LogisticaApiService logistica;
    @MockitoBean DonantesApiService donantes;
    @MockitoBean UsuarioSesionService usuarios;
    @MockitoBean FotosEntregasService fotos;

    @Test void tablasYFormulariosRenderizanSinCargaDeRecepcionParaAdministracion() throws Exception {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Administración", "AD", "ADMIN", "Administrador", "/admin", Map.of(), null, 0, "1"));
        when(donaciones.filasAdmin()).thenReturn(List.of(
                new DonacionFila("Ana Pérez", "Vestimenta", "Abrigos", "30 u.", "No aplica", "Hogar Esperanza", "Entregada", "chip-route", "ana", false, "Abrigos", "30 abrigos de invierno", 71L),
                new DonacionFila("Cooperativa del Sur", "Alimentos", "No perecederos", "80 kg", "10/12/2026", "Comedor Los Pinos", "Entrega fallida", "chip-alert", "cooperativa", false, "Alimentos", "Alimentos", 72L),
                new DonacionFila("María García", "Mobiliario", "Mesas", "4 u.", "No aplica", "Sin asignar", "En depósito", "chip-neutral", "maria", true, "Mesas", "Mesas", 73L)));
        when(logistica.obtenerChoferes()).thenReturn(List.of(new ChoferDTO(1L, "Ana", "Pérez", "30123456", "11 2345 6789", true)));
        when(donantes.obtenerCategorias()).thenReturn(List.of(new CategoriaDTO(1L, "Vestimenta", true, false,
                List.of(new CategoriaDTO.SubCategoriaResumenDTO(1L, "Abrigos"), new CategoriaDTO.SubCategoriaResumenDTO(2L, "Calzado")))));
        when(donantes.obtenerRubros()).thenReturn(List.of(new RubroDTO(1L, "Industria textil"), new RubroDTO(2L, "Comercio")));
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(
                UsernamePasswordAuthenticationToken.authenticated("admin", null, AuthorityUtils.createAuthorityList("ROLE_ADMIN"))));
        String csrf = null;
        for (String pagina : List.of("donaciones", "choferes", "catalogos")) {
            String html = mvc.perform(get("/admin/" + pagina).session(session)).andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertFalse(html.contains("<th class=\"sr-only\">Acciones"));
            assertFalse(html.contains("Guardar fotos de recepción"));
            var css = java.util.regex.Pattern.compile("href=\"(/css/styles-[a-f0-9]{32}\\.css)\"").matcher(html);
            assertTrue(css.find(), "La página debe versionar los estilos para evitar versiones antiguas en caché");
            mvc.perform(get(css.group(1))).andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("input:not([type])")));
            var matcher = java.util.regex.Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
            assertTrue(matcher.find()); csrf = matcher.group(1);
            String destino = System.getenv("UI_PREVIEW_DIR");
            if (destino != null) { Files.createDirectories(Path.of(destino)); Files.writeString(Path.of(destino, pagina + ".html"), html); }
        }
        mvc.perform(post("/admin/donaciones/entregas/10/fotos").session(session).param("_csrf", csrf)).andExpect(status().isForbidden());
    }
}
