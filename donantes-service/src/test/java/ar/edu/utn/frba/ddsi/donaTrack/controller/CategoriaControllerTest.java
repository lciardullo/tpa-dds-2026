package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.CategoriaController;
import ar.edu.utn.frba.dtos.categoria.CategoriaResponse;
import ar.edu.utn.frba.dtos.categoria.CategoriaSummaryResponse;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private CategoriaService service;

    @Test
    void creaCategoriaYSubCategoria() throws Exception {
        CategoriaResponse categoria = new CategoriaResponse(1L, "Mobiliario", true, false, List.of());
        when(service.create(any())).thenReturn(categoria);
        mockMvc.perform(post("/api/v1/categorias").contentType(APPLICATION_JSON)
                        .content("""
                                {"nombre":"Mobiliario","requiereEstado":true,"requiereFechaVencimiento":false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Mobiliario"));

        SubCategoriaResponse silla = new SubCategoriaResponse(1L, "Sillas",
                new CategoriaSummaryResponse(1L, "Mobiliario", true, false));
        when(service.addSubCategoria(eq(1L), any())).thenReturn(silla);
        mockMvc.perform(post("/api/v1/categorias/1/subcategorias").contentType(APPLICATION_JSON)
                        .content("""
                                {"nombre":"Sillas"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria.requiereEstado").value(true));
    }
}
