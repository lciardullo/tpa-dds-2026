package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.client.planificador.PlanificadorRutasClient;
import ar.edu.utn.frba.integration.planificador.dto.GetRouteStatusResponseDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.integration.planificador.dto.RouteResultDto;
import ar.edu.utn.frba.integration.planificador.dto.StopDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanificadorRutasAdapterTest {

    @Mock
    private PlanificadorRutasClient planificadorRutasClient;

    @Test
    void deberiaAdaptarLaRespuestaDelPlanificadorExternoADominio() {
        PlanificadorRutasAdapter adapter = new PlanificadorRutasAdapter(
                planificadorRutasClient,
                new PlanificadorRutasHelper(),
                -34.603722,
                -58.381592,
                "Deposito UTN Solidaria"
        );

        GetRouteStatusResponseDto respuestaExterna = new GetRouteStatusResponseDto(
                "req-123",
                "COMPLETED",
                "2026-06-29T02:00:00Z",
                "2026-06-29T02:05:00Z",
                new PlanningResultDto(
                        List.of(new RouteResultDto(
                                "7",
                                "route-001",
                                "2026-06-30T08:00:00Z",
                                "2026-06-30T12:00:00Z",
                                12.5,
                                240d,
                                List.of(new StopDto(1d, "15", "2026-06-30T09:00:00Z"))
                        )),
                        List.of()
                ),
                null
        );

        when(planificadorRutasClient.consultarEstado("req-123")).thenReturn(respuestaExterna);

        EstadoSolicitudPlanificacion estado = adapter.consultarEstado("req-123");

        assertEquals("req-123", estado.getRequestId());
        assertEquals("COMPLETED", estado.getStatus());
        assertNull(estado.getError());
        assertNotNull(estado.getDatosRutasPlanificadas());
        assertEquals(1, estado.getDatosRutasPlanificadas().getRutas().size());
        assertEquals(7L, estado.getDatosRutasPlanificadas().getRutas().getFirst().getCamionId());
        assertEquals(1, estado.getDatosRutasPlanificadas().getRutas().getFirst().getEntregasIds().size());
        assertEquals(15L, estado.getDatosRutasPlanificadas().getRutas().getFirst().getEntregasIds().getFirst());
    }
}
