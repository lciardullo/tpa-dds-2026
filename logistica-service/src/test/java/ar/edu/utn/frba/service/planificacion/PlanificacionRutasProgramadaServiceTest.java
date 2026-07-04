package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.TransformadorPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.planificacion.PartidorDeEntregas;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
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
    private TransformadorPlanificacion transformadorPlanificacion;

    @Mock
    private CamionRepository camionRepository;

    @Mock
    private EntregaRepository entregaRepository;

    @Mock
    private SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;

    @Mock
    private MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;

    @Mock
    private PartidorDeEntregas partidorDeEntregas;

    @Test
    void deberiaEnviarLasDonacionesAlPlanificadorEnLotesDeHastaCien() {
        PlanificacionRutasProgramadaService service = new PlanificacionRutasProgramadaService(
                dataProvider,
                planificacionRutas,
                transformadorPlanificacion,
                camionRepository,
                entregaRepository,
                solicitudPlanificacionPendienteRepository,
                materializacionRutasPlanificadasService,
                partidorDeEntregas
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
        when(planificacionRutas.solicitarPlanificacion(anyList(), anyList()))
                .thenReturn("req-1", "req-2", "req-3");

        service.planificarRutasDelDiaSiguiente();

        verify(planificacionRutas, times(3)).solicitarPlanificacion(anyList(), anyList());
        verify(solicitudPlanificacionPendienteRepository, times(1)).save("req-1");
        verify(solicitudPlanificacionPendienteRepository, times(1)).save("req-2");
        verify(solicitudPlanificacionPendienteRepository, times(1)).save("req-3");
    }
}
