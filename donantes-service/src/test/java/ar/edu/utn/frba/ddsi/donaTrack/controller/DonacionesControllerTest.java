package ar.edu.utn.frba.ddsi.donaTrack.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.controller.DonacionController;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;

@WebMvcTest(DonacionController.class)
class DonacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionService donacionService;

  @Test
  void getDonacionesRetornaMensajeDelServicio() throws Exception {
    mockMvc.perform(get("/api/v1/donaciones/donaciones"))
        .andExpect(status().isOk())
        .andExpect(content().string("Hola desde el servicio de Donaciones."));
  }

  @Test
  void marcarEnDepositoRetornaNoContent() throws Exception {
    mockMvc.perform(patch("/api/v1/donaciones/segmentadas/15/en-deposito"))
        .andExpect(status().isNoContent());

    verify(donacionService).marcarEnDeposito(15L);
  }

  @Test
  void marcarEntregadaRetornaNoContent() throws Exception {
    mockMvc.perform(patch("/api/v1/donaciones/segmentadas/15/entregada"))
        .andExpect(status().isNoContent());

    verify(donacionService).marcarEntregada(15L);
  }

  @Test
  void marcarVencidaRetornaNoContent() throws Exception {
    mockMvc.perform(patch("/api/v1/donaciones/segmentadas/15/vencida"))
        .andExpect(status().isNoContent());
    verify(donacionService).marcarVencida(15L);
  }
}
