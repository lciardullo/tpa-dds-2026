package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.NecesidadExtraordinariaController;
import ar.edu.utn.frba.controller.NecesidadRecurrenteController;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.categoria.CategoriaSummaryResponse;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({NecesidadRecurrenteController.class, NecesidadExtraordinariaController.class})
class NecesidadesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NecesidadRecurrenteService necesidadRecurrenteService;

    @MockitoBean
    private NecesidadExtraordinariaService necesidadExtraordinariaService;

    @Test
    void getNecesidadesRecurrentesRetornaLista() throws Exception {
        SubCategoriaResponse subCategoria = subCategoria("Ropa de abrigo", "Vestimenta");
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Camperas para invierno",
                subCategoria,
                12.0,
                Frecuencia.MENSUAL,
                1L
        );

        when(necesidadRecurrenteService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/necesidades/recurrentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").value("Camperas para invierno"))
                .andExpect(jsonPath("$[0].subCategoria.nombre").value("Ropa de abrigo"))
                .andExpect(jsonPath("$[0].idEntidadBeneficiaria").value(1))
                .andExpect(jsonPath("$[0].cantRequerida").value(12.0))
                .andExpect(jsonPath("$[0].frecuencia").value("MENSUAL"));
    }

    @Test
    void getNecesidadRecurrentePorIdRetornaElemento() throws Exception {
        SubCategoriaResponse subCategoria = subCategoria("Leche", "Alimentos");
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Leche larga vida",
                subCategoria,
                20.0,
                Frecuencia.SEMANAL,
                1L
        );

        when(necesidadRecurrenteService.findById(7L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/necesidades/recurrentes/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Leche larga vida"))
                .andExpect(jsonPath("$.subCategoria.nombre").value("Leche"))
                .andExpect(jsonPath("$.frecuencia").value("SEMANAL"));
    }

    @Test
    void putNecesidadRecurrenteRetornaElementoActualizado() throws Exception {
        String request = """
                {
                  "id": 3,
                  "subCategoriaId": 6,
                  "descripcion": "Paracetamol",
                  "cantRequerida": 30.0,
                  "frecuencia": "MENSUAL"
                }
                """;
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Paracetamol",
                subCategoria("Medicamentos", "Salud"),
                30.0,
                Frecuencia.MENSUAL,
                1L
        );

        when(necesidadRecurrenteService.update(any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/necesidades/recurrentes")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Paracetamol"))
                .andExpect(jsonPath("$.subCategoria.nombre").value("Medicamentos"))
                .andExpect(jsonPath("$.frecuencia").value("MENSUAL"));
    }

    @Test
    void getNecesidadesExtraordinariasRetornaLista() throws Exception {
        SubCategoriaResponse subCategoria = subCategoria("Colchones", "Mobiliario");
        NecesidadExtraordinariaResponse response = new NecesidadExtraordinariaResponse(
                "Colchones por inundacion",
                subCategoria,
                8.0,
                2L
        );

        when(necesidadExtraordinariaService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/necesidades/extraordinarias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").value("Colchones por inundacion"))
                .andExpect(jsonPath("$[0].subCategoria.nombre").value("Colchones"))
                .andExpect(jsonPath("$[0].idEntidadBeneficiaria").value(2))
                .andExpect(jsonPath("$[0].cantRequerida").value(8.0));
    }

    @Test
    void putNecesidadExtraordinariaRetornaElementoActualizado() throws Exception {
        String request = """
                {
                  "id": 4,
                  "subCategoriaId": 8,
                  "descripcion": "Bidones de agua",
                  "cantRequerida": 40.0
                }
                """;
        NecesidadExtraordinariaResponse response = new NecesidadExtraordinariaResponse(
                "Bidones de agua",
                subCategoria("Agua", "Alimentos"),
                40.0,
                2L
        );

        when(necesidadExtraordinariaService.update(any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/necesidades/extraordinarias")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Bidones de agua"))
                .andExpect(jsonPath("$.subCategoria.nombre").value("Agua"))
                .andExpect(jsonPath("$.cantRequerida").value(40.0));
    }

    private SubCategoriaResponse subCategoria(String nombre, String categoria) {
        return new SubCategoriaResponse(1L, nombre,
                new CategoriaSummaryResponse(1L, categoria, false, false));
    }
}
