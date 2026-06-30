package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.CamionEntregaPlanificada;
import ar.edu.utn.frba.domain.adapter.DatosRutasPlanificadas;
import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.EstadoSolicitudPlanificacion;
import ar.edu.utn.frba.domain.adapter.TransformadorPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlanificacionRutasProgramadaService {

    private static final int TAMANIO_MAXIMO_LOTE = 100;

    private final PlanificacionDataProvider dataProvider;
    private final PlanificacionRutas planificacionRutas;
    private final TransformadorPlanificacion transformadorPlanificacion;
    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;
    private final SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;
    private final MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;

    public PlanificacionRutasProgramadaService(
            PlanificacionDataProvider dataProvider,
            PlanificacionRutas planificacionRutas,
            TransformadorPlanificacion transformadorPlanificacion,
            CamionRepository camionRepository,
            EntregaRepository entregaRepository,
            SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository,
            MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService) {
        this.dataProvider = dataProvider;
        this.planificacionRutas = planificacionRutas;
        this.transformadorPlanificacion = transformadorPlanificacion;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
        this.solicitudPlanificacionPendienteRepository = solicitudPlanificacionPendienteRepository;
        this.materializacionRutasPlanificadasService = materializacionRutasPlanificadasService;
    }

    @Scheduled(cron = "${logistica.planificacion.cron:0 0 2 * * *}")
    public void planificarRutasDelDiaSiguiente() {
        List<Entrega> entregas = dataProvider.obtenerDonacionesAsignadasParaPlanificar();
        List<Camion> camiones = dataProvider.obtenerCamionesDisponibles();

        if (entregas.isEmpty() || camiones.isEmpty()) {
            return;
        }

        for (List<Entrega> lote : partirEnLotes(entregas, TAMANIO_MAXIMO_LOTE)) {
            String requestId = planificacionRutas.solicitarPlanificacion(camiones, lote);
            solicitudPlanificacionPendienteRepository.save(requestId);
        }
    }

    @Scheduled(cron = "${logistica.planificacion.polling-cron:0 */5 * * * *}")
    public void materializarRutasPlanificadasCompletadas() {
        for (String requestId : solicitudPlanificacionPendienteRepository.findAllRequestIds()) {
            EstadoSolicitudPlanificacion estado = planificacionRutas.consultarEstado(requestId);

            if ("COMPLETED".equalsIgnoreCase(estado.getStatus())) {
                List<CamionEntregaPlanificada> asignaciones = completarAsignacionesPlanificadas(estado.getDatosRutasPlanificadas());
                List<RutaPlanificada> rutasPlanificadas = transformadorPlanificacion.transformar(asignaciones);
                materializacionRutasPlanificadasService.materializar(rutasPlanificadas);
                solicitudPlanificacionPendienteRepository.deleteByRequestId(requestId);
            } else if ("FAILED".equalsIgnoreCase(estado.getStatus())) {
                solicitudPlanificacionPendienteRepository.deleteByRequestId(requestId);
            }
        }
    }

    private List<List<Entrega>> partirEnLotes(List<Entrega> entregas, int tamanioLote) {
        List<List<Entrega>> lotes = new ArrayList<>();

        for (int inicio = 0; inicio < entregas.size(); inicio += tamanioLote) {
            int fin = Math.min(inicio + tamanioLote, entregas.size());
            lotes.add(entregas.subList(inicio, fin));
        }

        return lotes;
    }

    private List<CamionEntregaPlanificada> completarAsignacionesPlanificadas(DatosRutasPlanificadas datosRutasPlanificadas) {
        if (datosRutasPlanificadas == null || datosRutasPlanificadas.getRutas().isEmpty()) {
            return List.of();
        }

        return datosRutasPlanificadas.getRutas().stream()
                .map(ruta -> new CamionEntregaPlanificada(
                        getCamionOrThrow(ruta.getCamionId()),
                        ruta.getEntregasIds().stream()
                                .map(this::getEntregaOrThrow)
                                .toList()
                ))
                .toList();
    }

    private Camion getCamionOrThrow(Long camionId) {
        return camionRepository.findById(camionId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro camion con id " + camionId));
    }

    private Entrega getEntregaOrThrow(Long entregaId) {
        return entregaRepository.findById(entregaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entrega con id " + entregaId));
    }
}
