package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.PlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.EstadoSolicitudPlanificacion;
import ar.edu.utn.frba.domain.adapter.SolicitudPlanificacionRutas;
import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TimeWindowPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.WarehousePlanificacion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PlanificacionRutasProgramadaService {

    private static final int TAMANIO_MAXIMO_LOTE = 100;

    private final PlanificacionDataProvider dataProvider;
    private final PlanificacionRutas planificacionRutas;
    private final SolicitudesPlanificacionPendientesService solicitudesPendientesService;
    private final MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService;
    private final WarehousePlanificacion deposito;

    public PlanificacionRutasProgramadaService(
            PlanificacionDataProvider dataProvider,
            PlanificacionRutas planificacionRutas,
            SolicitudesPlanificacionPendientesService solicitudesPendientesService,
            MaterializacionRutasPlanificadasService materializacionRutasPlanificadasService,
            @Value("${logistica.deposito.latitud:-34.603722}") Double depositoLatitud,
            @Value("${logistica.deposito.longitud:-58.381592}") Double depositoLongitud,
            @Value("${logistica.deposito.direccion:Deposito UTN Solidaria}") String depositoDireccion) {
        this.dataProvider = dataProvider;
        this.planificacionRutas = planificacionRutas;
        this.solicitudesPendientesService = solicitudesPendientesService;
        this.materializacionRutasPlanificadasService = materializacionRutasPlanificadasService;
        this.deposito = new WarehousePlanificacion(depositoLatitud, depositoLongitud, depositoDireccion);
    }

    @Scheduled(cron = "${logistica.planificacion.cron:0 0 2 * * *}")
    public void planificarRutasDelDiaSiguiente() {
        List<DeliveryPlanificacion> entregas = dataProvider.obtenerDonacionesAsignadasParaPlanificar();
        List<TruckPlanificacion> camiones = dataProvider.obtenerCamionesDisponibles();

        if (entregas.isEmpty() || camiones.isEmpty()) {
            return;
        }

        for (List<DeliveryPlanificacion> lote : partirEnLotes(entregas, TAMANIO_MAXIMO_LOTE)) {
            SolicitudPlanificacionRutas solicitud = new SolicitudPlanificacionRutas(
                    generarRequestId(),
                    ventanaOperativaDiaSiguiente(),
                    deposito,
                    lote,
                    camiones
            );

            planificacionRutas.solicitarPlanificacion(solicitud);
            solicitudesPendientesService.registrar(solicitud.requestId());
        }
    }

    @Scheduled(cron = "${logistica.planificacion.polling-cron:0 */5 * * * *}")
    public void materializarRutasPlanificadasCompletadas() {
        for (String requestId : solicitudesPendientesService.listarPendientes()) {
            EstadoSolicitudPlanificacion estado = planificacionRutas.consultarEstado(requestId);

            if ("COMPLETED".equalsIgnoreCase(estado.status())) {
                materializacionRutasPlanificadasService.materializar(estado.resultado());
                solicitudesPendientesService.completar(requestId);
            } else if ("FAILED".equalsIgnoreCase(estado.status())) {
                solicitudesPendientesService.completar(requestId);
            }
        }
    }

    private TimeWindowPlanificacion ventanaOperativaDiaSiguiente() {
        LocalDate manana = LocalDate.now().plusDays(1);
        OffsetDateTime inicio = manana.atTime(8, 0).atOffset(ZoneOffset.UTC);
        OffsetDateTime fin = manana.atTime(18, 0).atOffset(ZoneOffset.UTC);
        return new TimeWindowPlanificacion(
                inicio.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                fin.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        );
    }

    private String generarRequestId() {
        return UUID.randomUUID().toString();
    }

    private List<List<DeliveryPlanificacion>> partirEnLotes(List<DeliveryPlanificacion> entregas, int tamanioLote) {
        List<List<DeliveryPlanificacion>> lotes = new ArrayList<>();

        for (int inicio = 0; inicio < entregas.size(); inicio += tamanioLote) {
            int fin = Math.min(inicio + tamanioLote, entregas.size());
            lotes.add(entregas.subList(inicio, fin));
        }

        return lotes;
    }
}
