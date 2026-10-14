package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.DonacionController;
import ar.edu.utn.frba.controller.DonacionErroresHandler;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DonacionValidacionControllerTest {
    @Test void retrocederUnaEntregadaResponde409ConElMotivo() throws Exception {
        DonacionService service = mock(DonacionService.class);
        doThrow(new BusinessException("Transición inválida desde Entregada hacia Lista Para Entregar"))
                .when(service).marcarListaParaEntregar(23L);
        MockMvcBuilders.standaloneSetup(new DonacionController(service))
                .setControllerAdvice(new DonacionErroresHandler()).build()
                .perform(patch("/api/v1/donaciones/segmentadas/23/lista-para-entregar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Transición inválida desde Entregada hacia Lista Para Entregar"));
    }

    @Test void fechaRequeridaFaltanteResponde400ConElMotivo() throws Exception {
        DonacionService service = mock(DonacionService.class);
        when(service.create(any())).thenThrow(new IllegalArgumentException(
                "La categoria requiere indicar la fecha de vencimiento"));
        MockMvcBuilders.standaloneSetup(new DonacionController(service)).build()
                .perform(post("/api/v1/donaciones").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La categoria requiere indicar la fecha de vencimiento"));
    }
}
