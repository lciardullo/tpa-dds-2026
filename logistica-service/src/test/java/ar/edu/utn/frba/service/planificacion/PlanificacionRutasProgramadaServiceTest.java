package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.SolicitudPlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanificacionRutasProgramadaServiceTest {

    @Mock
    private PlanificacionDataProvider dataProvider;

    @Mock
    private PlanificacionRutas planificacionRutas;

    @Mock
    private SolicitudesPlanificacionPendientesService solicitudesPendientesService;

    @Mock
    private MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;

    @Test
    void deberiaEnviarLasDonacionesAlPlanificadorEnLotesDeHastaCien() {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                solicitudesPendientesService,
                materializacionRutasPlanificadasService,
                -34.603722,
                -58.381592,
                "Deposito UTN Solidaria"
        );

        List<DeliveryPlanificacion> entregas = IntStream.rangeClosed(1, 250)
                .mapToObj(i -> new DeliveryPlanificacion(
                        String.valueOf(i),
                        null,
                        null,
                        "Direccion " + i,
                        10d,
                        1d
                ))
                .toList();
        List<TruckPlanificacion> camiones = List.of(
                new TruckPlanificacion("1", 1000d, 10d),
                new TruckPlanificacion("2", 1000d, 10d)
        );

        when(dataProvider.obtenerDonacionesAsignadasParaPlanificar()).thenReturn(entregas);
        when(dataProvider.obtenerCamionesDisponibles()).thenReturn(camiones);

        service.planificarRutasDelDiaSiguiente();

        ArgumentCaptor<SolicitudPlanificacionRutas> captor = ArgumentCaptor.forClass(SolicitudPlanificacionRutas.class);
        verify(planificacionRutas, times(3)).solicitarPlanificacion(captor.capture());
        verify(solicitudesPendientesService, times(3)).registrar(org.mockito.ArgumentMatchers.anyString());

        List<SolicitudPlanificacionRutas> solicitudes = captor.getAllValues();
        assertEquals(100, solicitudes.get(0).deliveries().size());
        assertEquals(100, solicitudes.get(1).deliveries().size());
        assertEquals(50, solicitudes.get(2).deliveries().size());
    }
}
