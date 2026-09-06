package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.CamionEntregaPlanificada;
import ar.edu.utn.frba.domain.adapter.DatosRutasPlanificadas;
import ar.edu.utn.frba.domain.adapter.PlanificadorRutasAdapter;
import ar.edu.utn.frba.domain.adapter.TransformadorPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import ar.edu.utn.frba.service.callback.PlanificadorCallbackService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProcesamientoResultadoPlanificacionService {

    private final PlanificadorRutasAdapter planificadorRutasAdapter;
    private final TransformadorPlanificacion transformadorPlanificacion;
    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;
    private final MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;
    private final SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;
    private final PlanificadorCallbackService planificadorCallbackService;

    public ProcesamientoResultadoPlanificacionService(PlanificadorRutasAdapter planificadorRutasAdapter,
                                                      TransformadorPlanificacion transformadorPlanificacion,
                                                      CamionRepository camionRepository,
                                                      EntregaRepository entregaRepository,
                                                      MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService,
                                                      SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository,
                                                      PlanificadorCallbackService planificadorCallbackService) {
        this.planificadorRutasAdapter = planificadorRutasAdapter;
        this.transformadorPlanificacion = transformadorPlanificacion;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
        this.materializacionRutasPlanificadasService = materializacionRutasPlanificadasService;
        this.solicitudPlanificacionPendienteRepository = solicitudPlanificacionPendienteRepository;
        this.planificadorCallbackService = planificadorCallbackService;
    }

    public ResultadoPlanificacion procesarResultadoExitoso(String requestId, PlanningResultDto resultado) {
        return procesarResultadoExitoso(requestId, planificadorRutasAdapter.adaptarDatosRutasPlanificadas(resultado));
    }

    public ResultadoPlanificacion procesarResultadoExitoso(String requestId, DatosRutasPlanificadas datosRutasPlanificadas) {
        if (!solicitudPlanificacionPendienteRepository.claimByRequestId(requestId)) {
            return new ResultadoPlanificacion();
        }

        try {
            List<CamionEntregaPlanificada> asignaciones = completarAsignacionesPlanificadas(datosRutasPlanificadas);
            List<RutaPlanificada> rutasPlanificadas = transformadorPlanificacion.transformar(asignaciones);

            if (!rutasPlanificadas.isEmpty()) {
                materializacionRutasPlanificadasService.materializar(rutasPlanificadas);
            }

            ResultadoPlanificacion resultadoPlanificacion = new ResultadoPlanificacion();
            rutasPlanificadas.forEach(resultadoPlanificacion::agregarRutaPlanificada);
            ResultadoPlanificacion resultadoRegistrado = planificadorCallbackService.registrarResultado(resultadoPlanificacion);
            eliminarSolicitudPendiente(requestId);
            return resultadoRegistrado;
        } catch (RuntimeException e) {
            solicitudPlanificacionPendienteRepository.releaseClaim(requestId);
            throw e;
        }
    }

    public void procesarResultadoFallido(String requestId) {
        if (solicitudPlanificacionPendienteRepository.claimByRequestId(requestId)) {
            eliminarSolicitudPendiente(requestId);
        }
    }

    private List<CamionEntregaPlanificada> completarAsignacionesPlanificadas(DatosRutasPlanificadas datosRutasPlanificadas) {
        if (datosRutasPlanificadas == null || datosRutasPlanificadas.getRutas().isEmpty()) {
            return List.of();
        }

        return datosRutasPlanificadas.getRutas().stream()
                .map(ruta -> {
                    Optional<Camion> camion = getCamion(ruta.getCamionId());
                    List<Entrega> entregas = ruta.getEntregasIds().stream()
                            .map(this::getEntrega)
                            .flatMap(Optional::stream)
                            .toList();

                    if (camion.isEmpty() || entregas.isEmpty()) {
                        return null;
                    }

                    return new CamionEntregaPlanificada(camion.get(), entregas);
                })
                .filter(asignacion -> asignacion != null)
                .toList();
    }

    private Optional<Camion> getCamion(Long camionId) {
        if (camionId == null) {
            return Optional.empty();
        }
        return camionRepository.findById(camionId);
    }

    private Optional<Entrega> getEntrega(Long entregaId) {
        if (entregaId == null) {
            return Optional.empty();
        }
        return entregaRepository.findById(entregaId);
    }

    private void eliminarSolicitudPendiente(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            solicitudPlanificacionPendienteRepository.deleteByRequestId(requestId);
        }
    }
}
