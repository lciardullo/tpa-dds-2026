package ar.edu.utn.frba.ddsi.donaTrack.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.controller.DonacionesController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DonacionesController.class)
class DonacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void getRaizRetornaMensajeDelServicio() throws Exception {
    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string("Hola desde el servicio de Donaciones."));
  }

  @Test
  void getDonacionesRetornaMensajeDelServicio() throws Exception {
    mockMvc.perform(get("/donaciones"))
        .andExpect(status().isOk())
        .andExpect(content().string("Hola desde el servicio de Donaciones."));
  }
}
