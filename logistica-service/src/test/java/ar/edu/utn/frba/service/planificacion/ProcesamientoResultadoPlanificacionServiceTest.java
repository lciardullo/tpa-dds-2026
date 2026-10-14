package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.DatosRutasPlanificadas;
import ar.edu.utn.frba.domain.adapter.PlanificadorRutasAdapter;
import ar.edu.utn.frba.domain.adapter.RutaPlanificadaDatos;
import ar.edu.utn.frba.domain.adapter.TransformadorPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcesamientoResultadoPlanificacionServiceTest {

    @Mock
    private PlanificadorRutasAdapter planificadorRutasAdapter;

    @Mock
    private TransformadorPlanificacion transformadorPlanificacion;

    @Mock
    private CamionRepository camionRepository;

    @Mock
    private EntregaRepository entregaRepository;

    @Mock
    private MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;

    @Mock
    private SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;

    @Mock
    private PlanificadorCallbackService planificadorCallbackService;

    @Test
    void noDeberiaFallarSiLleganIdsExternosNoNumericos() {
        ProcesamientoResultadoPlanificacionService service = new ProcesamientoResultadoPlanificacionService(
                planificadorRutasAdapter,
                transformadorPlanificacion,
                camionRepository,
                entregaRepository,
                materializacionRutasPlanificadasService,
                solicitudPlanificacionPendienteRepository,
                planificadorCallbackService
        );

        DatosRutasPlanificadas datos = new DatosRutasPlanificadas(List.of(
                new RutaPlanificadaDatos(null, List.of())
        ));
        ArgumentCaptor<ResultadoPlanificacion> captor = ArgumentCaptor.forClass(ResultadoPlanificacion.class);
        when(transformadorPlanificacion.transformar(List.of())).thenReturn(List.of());
        when(solicitudPlanificacionPendienteRepository.claimByRequestId("req-123")).thenReturn(true);
        when(planificadorCallbackService.registrarResultado(any(ResultadoPlanificacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.procesarResultadoExitoso("req-123", datos);

        verify(materializacionRutasPlanificadasService, never()).materializar(any());
        verify(planificadorCallbackService).registrarResultado(captor.capture());
        verify(solicitudPlanificacionPendienteRepository).deleteByRequestId("req-123");
        assertTrue(captor.getValue().getRutasPlanificadas().isEmpty());
    }

    @Test
    void deberiaMaterializarYRegistrarCuandoLosIdsSonValidos() {
        ProcesamientoResultadoPlanificacionService service = new ProcesamientoResultadoPlanificacionService(
                planificadorRutasAdapter,
                transformadorPlanificacion,
                camionRepository,
                entregaRepository,
                materializacionRutasPlanificadasService,
                solicitudPlanificacionPendienteRepository,
                planificadorCallbackService
        );

        Camion camion = new Camion("AAA111", 10, 3, 1000);
        camion.setId(1L);
        Entrega entrega = new Entrega(2L, "entidad-1", "10", null, 1d, 1d, EstadoEntrega.PENDIENTE, null, null, false);
        DatosRutasPlanificadas datos = new DatosRutasPlanificadas(List.of(
                new RutaPlanificadaDatos(1L, List.of(2L))
        ));
        List<RutaPlanificada> rutas = List.of(new RutaPlanificada(camion, List.of(entrega)));

        when(camionRepository.findById(1L)).thenReturn(Optional.of(camion));
        when(entregaRepository.findById(2L)).thenReturn(Optional.of(entrega));
        when(solicitudPlanificacionPendienteRepository.claimByRequestId("req-456")).thenReturn(true);
        when(transformadorPlanificacion.transformar(any())).thenReturn(rutas);
        when(materializacionRutasPlanificadasService.materializar(rutas)).thenReturn(rutas);
        when(planificadorCallbackService.registrarResultado(any(ResultadoPlanificacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.procesarResultadoExitoso("req-456", datos);

        verify(materializacionRutasPlanificadasService).materializar(rutas);
        verify(planificadorCallbackService).registrarResultado(any(ResultadoPlanificacion.class));
        verify(solicitudPlanificacionPendienteRepository).deleteByRequestId("req-456");
    }

    @Test
    void registraUnResultadoVacioSiTodasLasRutasQuedaronObsoletas() {
        ProcesamientoResultadoPlanificacionService service = new ProcesamientoResultadoPlanificacionService(
                planificadorRutasAdapter, transformadorPlanificacion, camionRepository, entregaRepository,
                materializacionRutasPlanificadasService, solicitudPlanificacionPendienteRepository,
                planificadorCallbackService);
        Camion camion = new Camion("AAA111", 10, 3, 1000);
        Entrega entrega = new Entrega(2L, "1", "10", "99", null, 1d, 1d,
                EstadoEntrega.PENDIENTE, null, null, false);
        List<RutaPlanificada> rutas = List.of(new RutaPlanificada(camion, List.of(entrega)));
        when(camionRepository.findById(1L)).thenReturn(Optional.of(camion));
        when(entregaRepository.findById(2L)).thenReturn(Optional.of(entrega));
        when(solicitudPlanificacionPendienteRepository.claimByRequestId("req-obsoleto")).thenReturn(true);
        when(transformadorPlanificacion.transformar(any())).thenReturn(rutas);
        when(materializacionRutasPlanificadasService.materializar(rutas)).thenReturn(List.of());
        when(planificadorCallbackService.registrarResultado(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResultadoPlanificacion resultado = service.procesarResultadoExitoso("req-obsoleto",
                new DatosRutasPlanificadas(List.of(new RutaPlanificadaDatos(1L, List.of(2L)))));

        assertTrue(resultado.getRutasPlanificadas().isEmpty());
        verify(solicitudPlanificacionPendienteRepository).deleteByRequestId("req-obsoleto");
    }
}
