package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.EntregaPublicaDTO;
import ar.edu.utn.frba.frontend.dto.LandingStatsDTO;
import ar.edu.utn.frba.frontend.services.LandingApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HomeCarouselTest {
    @Autowired MockMvc mvc;
    @MockitoBean LandingApiService landing;

    @Test void muestraDatosPublicosConMiniaturasYConservaLasDonacionesSinFoto() throws Exception {
        var entregas = List.of(
                entrega("Comedor Los Pinos", "100 paquetes de fideos secos", "Cooperativa del Sur", "/imagenes/foto-publica.jpg"),
                entrega("Hogar Esperanza", "30 abrigos de invierno", "Comunidad Solidaria", null),
                entrega("Centro Comunitario", "12 cajas de alimentos", "Red de Vecinos", null),
                entrega("Biblioteca del Barrio", "40 libros infantiles", "Asociación Cultural", null));
        preparar(entregas);
        String html = mvc.perform(get("/")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("aria-roledescription=\"carrusel\""));
        assertTrue(html.contains("Comedor Los Pinos"));
        assertTrue(html.contains("Cooperativa del Sur"));
        assertTrue(html.contains("Fecha de entrega"));
        assertTrue(html.contains("15/10/2026"));
        assertTrue(html.contains("Sin foto pública"));
        assertTrue(html.contains("/imagenes/foto-publica.jpg"));
        assertTrue(html.contains("aria-label=\"4 de 4\""));
        assertFalse(html.contains("<dt>Categoría</dt>"));
        String preview = System.getenv("UI_PREVIEW_DIR");
        if (preview != null) {
            Files.createDirectories(Path.of(preview));
            Files.writeString(Path.of(preview, "home-carousel.html"), html);
        }
    }

    @Test void sinEntregasMuestraElEstadoVacioSinControlesDeCarrusel() throws Exception {
        preparar(List.of());
        String html = mvc.perform(get("/")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("Todavía no hay donaciones entregadas para mostrar."));
        assertFalse(html.contains("data-carousel-track"));
    }

    private void preparar(List<EntregaPublicaDTO> entregas) {
        when(landing.obtenerEntregasPublicas()).thenReturn(entregas);
        when(landing.destacadas(entregas)).thenReturn(entregas);
        when(landing.obtenerEstadisticas(entregas)).thenReturn(new LandingStatsDTO("4", "4", "4", "2"));
        when(landing.aJsonSeguro(entregas)).thenReturn("[]");
    }

    private EntregaPublicaDTO entrega(String entidad, String descripcion, String donante, String foto) {
        return new EntregaPublicaDTO(entidad, descripcion, donante, "15/10/2026", "15/10", "ultimo-mes", null, null, null, foto);
    }
}
