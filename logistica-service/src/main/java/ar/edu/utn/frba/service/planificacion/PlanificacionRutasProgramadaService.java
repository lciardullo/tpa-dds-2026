package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.EstadoSolicitudPlanificacion;
import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.planificacion.PartidorDeEntregas;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

@Service
public class PlanificacionRutasProgramadaService {

    private static final int TAMANIO_MAXIMO_LOTE = 100;
    private static final Logger log = LoggerFactory.getLogger(PlanificacionRutasProgramadaService.class);

    private final PlanificacionDataProvider dataProvider;
    private final PlanificacionRutas planificacionRutas;
    private final SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository;
    private final PartidorDeEntregas partidorDeEntregas;
    private final ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService;

    public PlanificacionRutasProgramadaService(
            PlanificacionDataProvider dataProvider,
            PlanificacionRutas planificacionRutas,
            SolicitudPlanificacionPendienteRepository solicitudPlanificacionPendienteRepository,
            PartidorDeEntregas partidorDeEntregas,
            ProcesamientoResultadoPlanificacionService procesamientoResultadoPlanificacionService) {
        this.dataProvider = dataProvider;
        this.planificacionRutas = planificacionRutas;
        this.solicitudPlanificacionPendienteRepository = solicitudPlanificacionPendienteRepository;
        this.partidorDeEntregas = partidorDeEntregas;
        this.procesamientoResultadoPlanificacionService = procesamientoResultadoPlanificacionService;
    }

    @Scheduled(cron = "${logistica.planificacion.cron:0 0 2 * * *}")
    public void planificarRutasDelDiaSiguiente() {
        solicitarPlanificacion();
    }

    public ResultadoSolicitudPlanificacion solicitarPlanificacion() {
        List<Entrega> entregas = dataProvider.obtenerDonacionesAsignadasParaPlanificar();
        List<Camion> camiones = dataProvider.obtenerCamionesDisponibles();

        if (entregas.isEmpty()) {
            String motivo = "No hay entregas asignadas para planificar.";
            log.error("Planificación no iniciada: {}", motivo);
            return ResultadoSolicitudPlanificacion.sinSolicitudes(motivo);
        }
        if (camiones.isEmpty()) {
            String motivo = "No hay camiones disponibles: no hay camiones activos o todos tienen una ruta en curso.";
            log.error("Planificación no iniciada: {}", motivo);
            return ResultadoSolicitudPlanificacion.sinSolicitudes(motivo);
        }

        List<String> requestIds = new ArrayList<>();
        for (List<Entrega> lote : partidorDeEntregas.partir(entregas, TAMANIO_MAXIMO_LOTE)) {
            String requestId = UUID.randomUUID().toString();
            solicitudPlanificacionPendienteRepository.save(requestId);
            try {
                planificacionRutas.solicitarPlanificacion(requestId, camiones, lote);
                requestIds.add(requestId);
            } catch (RuntimeException e) {
                solicitudPlanificacionPendienteRepository.deleteByRequestId(requestId);
                throw e;
            }
        }

        return new ResultadoSolicitudPlanificacion(requestIds, null);
    }

    @Scheduled(cron = "${logistica.planificacion.polling-cron:0 */5 * * * *}")
    public void materializarRutasPlanificadasCompletadas() {
        for (String requestId : solicitudPlanificacionPendienteRepository.findAllRequestIds()) {
            EstadoSolicitudPlanificacion estado = planificacionRutas.consultarEstado(requestId);

            if ("COMPLETED".equalsIgnoreCase(estado.getStatus())) {
                procesamientoResultadoPlanificacionService.procesarResultadoExitoso(requestId, estado.getDatosRutasPlanificadas());
            } else if ("FAILED".equalsIgnoreCase(estado.getStatus())) {
                procesamientoResultadoPlanificacionService.procesarResultadoFallido(requestId);
            }
        }
    }
}
