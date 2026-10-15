package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.IncentivosApiService;
import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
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
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
class AdminMisionesControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean IncentivosApiService incentivos;
    @MockitoBean ImagenesService imagenes;
    MockHttpSession session(String rol) {
        var s = new MockHttpSession();
        s.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null, AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return s;
    }
    String csrf(MockHttpSession s) throws Exception {
        String html = mvc.perform(get("/admin/misiones/nueva").session(s)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var match = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(match.find()); return match.group(1);
    }
    @Test void muestraCatalogoConImagenObjetivoYAcciones() throws Exception {
        String url = "/imagenes/" + UUID.randomUUID() + ".jpg";
        when(incentivos.catalogoMisiones()).thenReturn(List.of(new MisionCatalogoDTO(3L, "DONACIONES_EXITOSAS", "Tres aportes", "Descripción",
                "COLABORADOR", 1, 3, true, new InsigniaDTO(4L, "Aportes", "", url))));
        mvc.perform(get("/admin/misiones").session(session("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(containsString(url)))
                .andExpect(content().string(containsString("Cantidad de donaciones entregadas: 3")))
                .andExpect(content().string(containsString("/admin/misiones/3/eliminar")))
                .andExpect(content().string(containsString("Agregar nueva misión")));
    }
    @Test void creaConObjetivoElegidoImagenPersistidaYDescripcionAutomatica() throws Exception {
        var s = session("ADMIN"); String token = csrf(s);
        String url = "/imagenes/" + UUID.randomUUID() + ".jpg";
        when(imagenes.guardar(any(), eq(true), eq(Set.of()))).thenReturn(url);
        mvc.perform(multipart("/admin/misiones").file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", new byte[]{1}))
                        .session(s).param("_csrf", token).param("nombre", "Cinco aportes").param("tipo", "DONACIONES_EXITOSAS")
                        .param("objetivo", "5").param("categoria", "COLABORADOR").param("orden", "2"))
                .andExpect(redirectedUrl("/admin/misiones")).andExpect(flash().attribute("mensaje", "Misión creada correctamente."));
        var captor = org.mockito.ArgumentCaptor.forClass(MisionCreateDTO.class); verify(incentivos).crearMision(captor.capture());
        assertEquals(5, captor.getValue().objetivo()); assertEquals(url, captor.getValue().insignia().imagenBaseUrl());
        assertEquals("Cinco aportes", captor.getValue().insignia().nombre()); assertFalse(captor.getValue().descripcion().isBlank());
    }
    @Test void permiteAgregarImagenYEliminarDesdeElListado() throws Exception {
        var s = session("ADMIN"); String token = csrf(s); String url = "/imagenes/" + UUID.randomUUID() + ".png";
        when(imagenes.guardar(any(), eq(true), eq(Set.of()))).thenReturn(url);
        mvc.perform(multipart("/admin/misiones/3/imagen").file(new MockMultipartFile("foto", "foto.png", "image/png", new byte[]{1}))
                        .session(s).param("_csrf", token)).andExpect(redirectedUrl("/admin/misiones"));
        verify(incentivos).actualizarImagenMision(3L, url);
        mvc.perform(post("/admin/misiones/3/eliminar").session(s).param("_csrf", token)).andExpect(redirectedUrl("/admin/misiones"));
        verify(incentivos).eliminarMision(3L);
    }
    @Test void elOrdenVacioAgregaLaMisionAlFinalDeSuCategoria() throws Exception {
        var s = session("ADMIN"); String token = csrf(s);
        when(incentivos.catalogoMisiones()).thenReturn(List.of(
                new MisionCatalogoDTO(1L, "RACHA", "Primera", "", "COLABORADOR", 1, 2, true, null),
                new MisionCatalogoDTO(2L, "RACHA", "Otra categoría", "", "SOSTENEDOR", 10, 2, true, null)));
        mvc.perform(multipart("/admin/misiones").session(s).param("_csrf", token).param("nombre", "Siguiente")
                        .param("tipo", "RACHA").param("objetivo", "2").param("categoria", "COLABORADOR").param("orden", ""))
                .andExpect(redirectedUrl("/admin/misiones"));
        var captor = org.mockito.ArgumentCaptor.forClass(MisionCreateDTO.class); verify(incentivos).crearMision(captor.capture());
        assertEquals(2, captor.getValue().orden()); verifyNoInteractions(imagenes);
    }
    @Test void validaObjetivoAntesDeSubirImagenOPersistirYConservaElFormulario() throws Exception {
        var s = session("ADMIN"); String token = csrf(s);
        mvc.perform(multipart("/admin/misiones").session(s).param("_csrf", token).param("nombre", "Prueba").param("tipo", "RACHA")
                        .param("objetivo", "0").param("categoria", "COLABORADOR").param("orden", "1"))
                .andExpect(status().isOk()).andExpect(view().name("admin/misiones-nueva"))
                .andExpect(content().string(containsString("mayor que cero"))).andExpect(content().string(containsString("Prueba")));
        verifyNoInteractions(imagenes, incentivos);
    }
    @Test void requiereAdministradorYCsrfParaCrearCambiarImagenYEliminar() throws Exception {
        var s = session("ADMIN"); String token = csrf(s);
        for (String path : List.of("/admin/misiones", "/admin/misiones/3/imagen", "/admin/misiones/3/eliminar"))
            mvc.perform(post(path).session(s)).andExpect(redirectedUrl("/403?csrf"));
        s.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                session("DONANTE").getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        for (String path : List.of("/admin/misiones", "/admin/misiones/3/imagen", "/admin/misiones/3/eliminar"))
            mvc.perform(post(path).session(s).param("_csrf", token)).andExpect(status().isForbidden());
        verifyNoInteractions(imagenes, incentivos);
    }
}
