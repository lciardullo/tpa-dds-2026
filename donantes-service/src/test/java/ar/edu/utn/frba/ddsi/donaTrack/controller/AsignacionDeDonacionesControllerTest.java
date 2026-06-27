package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.AsignacionDeDonacionesController;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.dtos.asignacion.CandidatoResponse;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.EmailResponse;
import ar.edu.utn.frba.dtos.commonDto.TelefonoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AsignacionDeDonacionesController.class)
class AsignacionDeDonacionesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AsignacionDeDonacionesService asignacionDeDonacionesService;

    @Test
    void postRankingEjecutaAlgoritmosADemandaYRetornaResultadosSeparados() throws Exception {
        EntidadBeneficiariaResponse response = new EntidadBeneficiariaResponse(
                3L,
                "Fundacion Abrigo",
                new TelefonoResponse("1133445566"),
                List.of(new EmailResponse("contacto@abrigo.org")),
                new DireccionResponse("Calle 123", "10", "CABA", "Buenos Aires")
        );

        RankingAsignacionResponse ranking = new RankingAsignacionResponse(
                TipoAlgoritmoAsignacion.TODOS,
                List.of(new CandidatoResponse(response, BigDecimal.TEN)),
                List.of(new CandidatoResponse(response, BigDecimal.ONE)),
                List.of(new CandidatoResponse(response, BigDecimal.ZERO)),
                List.of(new CandidatoResponse(response, BigDecimal.TEN))
        );

        when(asignacionDeDonacionesService.obtenerRankingDeAsignacion(7L, TipoAlgoritmoAsignacion.TODOS))
                .thenReturn(ranking);

        mockMvc.perform(post("/api/v1/asignaciones/donaciones-segmentadas/7/ranking")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algoritmoSolicitado").value("TODOS"))
                .andExpect(jsonPath("$.compatibilidadSemantica[0].entidad.id").value(3))
                .andExpect(jsonPath("$.prioridadSubAtendidos[0].entidad.id").value(3))
                .andExpect(jsonPath("$.coincidencias[0].entidad.razonSocial").value("Fundacion Abrigo"))
                .andExpect(jsonPath("$.candidatosParaSeleccionFinal[0].entidad.telefono.valor").value("1133445566"));

        verify(asignacionDeDonacionesService).obtenerRankingDeAsignacion(7L, TipoAlgoritmoAsignacion.TODOS);
    }

    @Test
    void postRankingPermiteSeleccionarUnAlgoritmoEspecifico() throws Exception {
        RankingAsignacionResponse ranking = new RankingAsignacionResponse(
                TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA,
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        when(asignacionDeDonacionesService.obtenerRankingDeAsignacion(7L, TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA))
                .thenReturn(ranking);

        mockMvc.perform(post("/api/v1/asignaciones/donaciones-segmentadas/7/ranking")
                        .queryParam("algoritmo", "COMPATIBILIDAD_SEMANTICA")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algoritmoSolicitado").value("COMPATIBILIDAD_SEMANTICA"));

        verify(asignacionDeDonacionesService)
                .obtenerRankingDeAsignacion(7L, TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA);
    }
}
