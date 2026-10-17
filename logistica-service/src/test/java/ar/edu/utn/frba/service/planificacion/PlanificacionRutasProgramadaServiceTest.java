package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.planificacion.PartidorDeEntregas;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.IntStream;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class PlanificacionRutasProgramadaServiceTest {

    @Mock
    private PlanificacionDataProvider dataProvider;

    @Mock
    private PlanificacionRutas planificacionRutas;

    @Mock
    private SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;

    private final PartidorDeEntregas partidorDeEntregas = new PartidorDeEntregas();

    @Mock
    private ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService;

    @ParameterizedTest(name = "{0} entregas se planifican sin pérdidas ni duplicados")
    @ValueSource(ints = {1, 99, 100, 101, 200, 250})
    void enviaTodasLasEntregasEnLotesDeHastaCien(int cantidad) {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                solicitudPlanificacionPendienteRepository,
                partidorDeEntregas,
                procesamientoResultadoPlanificacionService
        );

        List<Entrega> entregas = IntStream.rangeClosed(1, cantidad)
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
        var resultado = service.solicitarPlanificacion();

        int cantidadLotes = (cantidad + 99) / 100;
        ArgumentCaptor<List<Entrega>> lotes = ArgumentCaptor.captor();
        var solicitudes = ArgumentCaptor.forClass(String.class);
        verify(planificacionRutas, times(cantidadLotes)).solicitarPlanificacion(solicitudes.capture(), eq(camiones), lotes.capture());
        assertEquals(entregas, lotes.getAllValues().stream().flatMap(List::stream).toList());
        assertTrue(lotes.getAllValues().stream().allMatch(lote -> !lote.isEmpty() && lote.size() <= 100));
        assertEquals(cantidadLotes, resultado.requestIds().stream().distinct().count());
        assertEquals(resultado.requestIds(), solicitudes.getAllValues());
        resultado.requestIds().forEach(id -> verify(solicitudPlanificacionPendienteRepository).save(id));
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
        verifyNoInteractions(planificacionRutas, solicitudPlanificacionPendienteRepository);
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
        verifyNoInteractions(planificacionRutas, solicitudPlanificacionPendienteRepository);
    }
}
