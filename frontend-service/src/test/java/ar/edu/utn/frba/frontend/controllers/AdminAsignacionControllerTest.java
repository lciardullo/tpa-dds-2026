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
    @MockitoBean ar.edu.utn.frba.frontend.services.DonantesApiService directorios;
    @MockitoBean ar.edu.utn.frba.frontend.services.imagenes.ImagenesService imagenes;
    @MockitoBean ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas;

    @Test void cargaFotoRealConMultipartYGuardaLaReferenciaDelSegmento() throws Exception {
        var session = session("ADMIN"); String token = csrf(session, "/admin/donaciones");
        String url = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        var archivo = new org.springframework.mock.web.MockMultipartFile("foto", "prueba.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(imagenes.guardar(any(), eq(true), eq(java.util.Set.of()))).thenReturn(url);
        mvc.perform(multipart("/admin/donaciones/segmentadas/71/foto").file(archivo).session(session).param("_csrf", token))
                .andExpect(redirectedUrl("/admin/donaciones")).andExpect(flash().attribute("mensaje", "Foto de la donación guardada."));
        verify(donaciones).actualizarFoto(71L, url);
    }

    @Test void renderizaGaleriaConFotosRealesDeLaEntregaDelSegmento() throws Exception {
        filas(new DonacionFila("QA", "Abrigo", "Camperas", "5 u.",
                "No aplica", "Entidad", "Entregada", "chip-route", "qa", false, "Camperas", "Camperas", 71L));
        String foto = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        when(fotosEntregas.paraSegmentos(List.of(71L))).thenReturn(java.util.Map.of(71L,
                new ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService.Galeria(15L, List.of(foto), false)));
        mvc.perform(get("/admin/donaciones").session(session("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("src=\"" + foto + "\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("/admin/donaciones/entregas/15/fotos"))));
    }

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
        filas(new DonacionFila("QA", "Abrigo", "Camperas", "5 u.",
                "No aplica", "—", "En depósito", "chip-route", "qa", true, "Camperas", "Camperas", 71L));
        when(donaciones.ranking(71L)).thenReturn(new RankingAsignacionDTO("TODOS", List.of(), List.of(), List.of(), List.of()));
        var session = session("ADMIN");
        String token = csrf(session, "/admin/donaciones");
        mvc.perform(get("/admin/donaciones").session(session)).andExpect(content().string(org.hamcrest.Matchers.containsString("data-segmentada-id=\"71\"")));
        mvc.perform(post("/admin/donaciones/segmentadas/71/ranking").session(session).header("X-CSRF-TOKEN", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.algoritmoSolicitado").value("TODOS"));
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session).param("_csrf", token).param("entidadId", "9").param("necesidadId", "12"))
                .andExpect(redirectedUrl("/admin/donaciones")).andExpect(flash().attribute("mensaje", "Donación asignada correctamente."));
        verify(donaciones).asignar(71L, 9L, 12L);
    }

    @Test void noPermiteAsignarSinCsrfNiConRolDonante() throws Exception {
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session("ADMIN")).param("entidadId", "9").param("necesidadId", "12"))
                .andExpect(redirectedUrl("/403?csrf"));
        var session = new MockHttpSession();
        String token = csrf(session, "/login");
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                session("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        mvc.perform(post("/admin/donaciones/segmentadas/71/ranking").session(session).header("X-CSRF-TOKEN", token))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/donaciones/segmentadas/71/asignar").session(session).param("_csrf", token).param("entidadId", "9").param("necesidadId", "12"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(donaciones);
    }

    @Test void adminMarcaVencimientoConFormularioYCsrf() throws Exception {
        filas(new DonacionFila("QA", "Alimentos", "Conservas", "5 u.",
                "01/01/2020", "—", "En depósito", "chip-route", "qa", false, "Conservas", "Conservas", 71L, true));
        var session = session("ADMIN");
        String token = csrf(session, "/admin/donaciones");
        mvc.perform(get("/admin/donaciones").session(session))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/donaciones/segmentadas/71/vencida")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Marcar vencida")));
        mvc.perform(post("/admin/donaciones/segmentadas/71/vencida").session(session).param("_csrf", token))
                .andExpect(redirectedUrl("/admin/donaciones"))
                .andExpect(flash().attribute("mensaje", "Donación marcada como vencida correctamente."));
        verify(donaciones).marcarVencida(71L);
    }

    private void filas(DonacionFila fila) {
        when(donaciones.pagina(null, "", "", null, List.of(), 0))
                .thenReturn(new ar.edu.utn.frba.frontend.dto.Pagina<>(List.of(fila), 0, true));
    }

    @Test void directorioAdminConservaLaBusquedaAlSaltarDePagina() throws Exception {
        var fila = new ar.edu.utn.frba.frontend.dto.DirectorioAdmin.Donante(
                java.util.UUID.randomUUID(), "Donante de prueba", "PERSONA", "correo@example.invalid", null);
        when(directorios.directorio("donantes", "A+B", 0, ar.edu.utn.frba.frontend.dto.DirectorioAdmin.Donante.class))
                .thenReturn(new ar.edu.utn.frba.frontend.dto.Pagina<>(List.of(fila), 0, false, 11));
        mvc.perform(get("/admin/donantes").param("buscar", "A+B").session(session("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Donante de prueba")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("pagina=1&amp;buscar=A%2BB")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("pagina=10&amp;buscar=A%2BB")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("aria-current=\"page\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("…")));
        mvc.perform(get("/admin/donantes").session(session("DONANTE"))).andExpect(status().isNotFound());
    }

    @Test void marcarVencidaNoAceptaOtroRolNiOmiteCsrf() throws Exception {
        mvc.perform(post("/admin/donaciones/segmentadas/71/vencida").session(session("ADMIN")))
                .andExpect(redirectedUrl("/403?csrf"));
        var session = new MockHttpSession(); String token = csrf(session, "/login");
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                session("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        mvc.perform(post("/admin/donaciones/segmentadas/71/vencida").session(session).param("_csrf", token))
                .andExpect(status().isForbidden());
        verifyNoInteractions(donaciones);
    }

    @Test void siElBackendRechazaNoMuestraUnVencimientoExitoso() throws Exception {
        doThrow(new IllegalArgumentException("La donación ya está asignada.")).when(donaciones).marcarVencida(71L);
        var session = session("ADMIN"); String token = csrf(session, "/admin/donaciones");
        mvc.perform(post("/admin/donaciones/segmentadas/71/vencida").session(session).param("_csrf", token))
                .andExpect(redirectedUrl("/admin/donaciones"))
                .andExpect(flash().attribute("error", "La donación ya está asignada."))
                .andExpect(flash().attributeCount(1));
    }
}
