package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.DonacionController;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DonacionValidacionControllerTest {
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
