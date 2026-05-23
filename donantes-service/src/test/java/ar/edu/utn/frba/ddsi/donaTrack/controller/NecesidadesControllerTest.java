package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.NecesidadExtraordinariaController;
import ar.edu.utn.frba.controller.NecesidadRecurrenteController;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        SubCategoria subCategoria = new SubCategoria("Ropa de abrigo", false, false);
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Camperas para invierno",
                subCategoria,
                12.0,
                Frecuencia.MENSUAL
        );

        when(necesidadRecurrenteService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/necesidades/recurrentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").value("Camperas para invierno"))
                .andExpect(jsonPath("$[0].subCategoria.nombre").value("Ropa de abrigo"))
                .andExpect(jsonPath("$[0].cantRequerida").value(12.0))
                .andExpect(jsonPath("$[0].frecuencia").value("MENSUAL"));
    }

    @Test
    void getNecesidadRecurrentePorIdRetornaElemento() throws Exception {
        SubCategoria subCategoria = new SubCategoria("Alimentos", false, true);
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Leche larga vida",
                subCategoria,
                20.0,
                Frecuencia.SEMANAL
        );

        when(necesidadRecurrenteService.findById(7L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/necesidades/recurrentes/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Leche larga vida"))
                .andExpect(jsonPath("$.subCategoria.nombre").value("Alimentos"))
                .andExpect(jsonPath("$.frecuencia").value("SEMANAL"));
    }

    @Test
    void postNecesidadRecurrenteRetornaCreated() throws Exception {
        String request = """
                {
                  "idEntidadBeneficiaria": 1,
                  "subCategoria": {
                    "nombre": "Higiene",
                    "requiereEstado": false,
                    "esPerecedero": false
                  },
                  "descripcion": "Jabon y shampoo",
                  "cantRequerida": 15.0,
                  "frecuencia": "MENSUAL"
                }
                """;

        when(necesidadRecurrenteService.crearNecesidadRecurrente(any())).thenReturn(null);

        mockMvc.perform(post("/api/v1/necesidades/recurrentes")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        verify(necesidadRecurrenteService).crearNecesidadRecurrente(any());
    }

    @Test
    void putNecesidadRecurrenteRetornaElementoActualizado() throws Exception {
        String request = """
                {
                  "id": 3,
                  "subCategoria": {
                    "nombre": "Medicamentos",
                    "requiereEstado": false,
                    "esPerecedero": false
                  },
                  "descripcion": "Paracetamol",
                  "cantRequerida": 30.0,
                  "frecuencia": "MENSUAL"
                }
                """;
        NecesidadRecurrenteResponse response = new NecesidadRecurrenteResponse(
                "Paracetamol",
                new SubCategoria("Medicamentos", false, false),
                30.0,
                Frecuencia.MENSUAL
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
    void deleteNecesidadRecurrenteRetornaNoContent() throws Exception {
        doNothing().when(necesidadRecurrenteService).deleteById(9L);

        mockMvc.perform(delete("/api/v1/necesidades/recurrentes/9"))
                .andExpect(status().isNoContent());

        verify(necesidadRecurrenteService).deleteById(9L);
    }

    @Test
    void getNecesidadesExtraordinariasRetornaLista() throws Exception {
        SubCategoria subCategoria = new SubCategoria("Colchones", false, false);
        NecesidadExtraordinariaResponse response = new NecesidadExtraordinariaResponse(
                "Colchones por inundacion",
                subCategoria,
                8.0
        );

        when(necesidadExtraordinariaService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/necesidades/extraordinarias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").value("Colchones por inundacion"))
                .andExpect(jsonPath("$[0].subCategoria.nombre").value("Colchones"))
                .andExpect(jsonPath("$[0].cantRequerida").value(8.0));
    }

    @Test
    void postNecesidadExtraordinariaRetornaCreated() throws Exception {
        String request = """
                {
                  "idEntidadBeneficiaria": 2,
                  "subCategoria": {
                    "nombre": "Frazadas",
                    "requiereEstado": false,
                    "esPerecedero": false
                  },
                  "descripcion": "Frazadas por emergencia climatica",
                  "cantRequerida": 25.0
                }
                """;

        when(necesidadExtraordinariaService.crearNecesidadExtraordinaria(any())).thenReturn(null);

        mockMvc.perform(post("/api/v1/necesidades/extraordinarias")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        verify(necesidadExtraordinariaService).crearNecesidadExtraordinaria(any());
    }

    @Test
    void putNecesidadExtraordinariaRetornaElementoActualizado() throws Exception {
        String request = """
                {
                  "id": 4,
                  "subCategoria": {
                    "nombre": "Agua",
                    "requiereEstado": false,
                    "esPerecedero": false
                  },
                  "descripcion": "Bidones de agua",
                  "cantRequerida": 40.0
                }
                """;
        NecesidadExtraordinariaResponse response = new NecesidadExtraordinariaResponse(
                "Bidones de agua",
                new SubCategoria("Agua", false, false),
                40.0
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

    @Test
    void deleteNecesidadExtraordinariaRetornaNoContent() throws Exception {
        doNothing().when(necesidadExtraordinariaService).deleteById(11L);

        mockMvc.perform(delete("/api/v1/necesidades/extraordinarias/11"))
                .andExpect(status().isNoContent());

        verify(necesidadExtraordinariaService).deleteById(11L);
    }
}
