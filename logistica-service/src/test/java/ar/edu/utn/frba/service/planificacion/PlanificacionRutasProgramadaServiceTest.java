package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.planificacion.PartidorDeEntregas;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.IntStream;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PlanificacionRutasProgramadaServiceTest {

    @Mock
    private PlanificacionDataProvider dataProvider;

    @Mock
    private PlanificacionRutas planificacionRutas;

    @Mock
    private SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;

    @Mock
    private PartidorDeEntregas partidorDeEntregas;

    @Mock
    private ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService;

    @Test
    void deberiaEnviarLasDonacionesAlPlanificadorEnLotesDeHastaCien() {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                solicitudPlanificacionPendienteRepository,
                partidorDeEntregas,
                procesamientoResultadoPlanificacionService
        );

        List<Entrega> entregas = IntStream.rangeClosed(1, 250)
                .mapToObj(i -> new Entrega(
                        (long) i,
                        "entidad-" + i,
                        "donacion-" + i,
                        new Direccion("Calle", String.valueOf(i), "Ciudad", "Provincia", 0d, 0d),
                        10d,
                        1d,
                        EstadoEntrega.PENDIENTE,
                        null,
                        null,
                        false
                ))
                .toList();
        Camion camion1 = new Camion("AAA111", 10, 3, 1000);
        camion1.setId(1L);
        Camion camion2 = new Camion("BBB222", 10, 3, 1000);
        camion2.setId(2L);
        List<Camion> camiones = List.of(camion1, camion2);

        when(dataProvider.obtenerDonacionesAsignadasParaPlanificar()).thenReturn(entregas);
        when(dataProvider.obtenerCamionesDisponibles()).thenReturn(camiones);
        when(partidorDeEntregas.partir(entregas, 100)).thenReturn(List.of(
                entregas.subList(0, 100),
                entregas.subList(100, 200),
                entregas.subList(200, 250)
        ));
        service.planificarRutasDelDiaSiguiente();

        verify(planificacionRutas, times(3)).solicitarPlanificacion(anyString(), anyList(), anyList());
        verify(solicitudPlanificacionPendienteRepository, times(3)).save(anyString());
    }

    @Test
    void deberiaInformarCuandoNoHayCamionesDisponibles() {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                solicitudPlanificacionPendienteRepository,
                partidorDeEntregas,
                procesamientoResultadoPlanificacionService
        );

        when(dataProvider.obtenerDonacionesAsignadasParaPlanificar()).thenReturn(List.of(new Entrega()));
        when(dataProvider.obtenerCamionesDisponibles()).thenReturn(List.of());

        ResultadoSolicitudPlanificacion resultado = service.solicitarPlanificacion();

        assertEquals(List.of(), resultado.requestIds());
        assertEquals("No hay camiones disponibles: no hay camiones activos o todos tienen una ruta en curso.", resultado.motivo());
    }

    @Test
    void deberiaInformarCuandoNoHayEntregasParaPlanificar() {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                solicitudPlanificacionPendienteRepository,
                partidorDeEntregas,
                procesamientoResultadoPlanificacionService
        );

        when(dataProvider.obtenerDonacionesAsignadasParaPlanificar()).thenReturn(List.of());
        when(dataProvider.obtenerCamionesDisponibles()).thenReturn(List.of(new Camion()));

        ResultadoSolicitudPlanificacion resultado = service.solicitarPlanificacion();

        assertEquals(List.of(), resultado.requestIds());
        assertEquals("No hay entregas asignadas para planificar.", resultado.motivo());
    }
}
