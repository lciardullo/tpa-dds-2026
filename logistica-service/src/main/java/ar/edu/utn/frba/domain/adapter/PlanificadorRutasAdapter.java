package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.client.planificador.PlanificadorRutasClient;
import ar.edu.utn.frba.domain.adapter.model.TimeWindowPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.WarehousePlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.integration.planificador.dto.GetRouteStatusResponseDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Component
public class PlanificadorRutasAdapter implements PlanificacionRutas {

    private final PlanificadorRutasClient planificadorRutasClient;
    private final PlanificadorRutasHelper planificadorRutasHelper;
    private final WarehousePlanificacion deposito;

    public PlanificadorRutasAdapter(PlanificadorRutasClient planificadorRutasClient,
                                    PlanificadorRutasHelper planificadorRutasHelper,
                                    @Value("${logistica.deposito.latitud:-34.603722}") Double depositoLatitud,
                                    @Value("${logistica.deposito.longitud:-58.381592}") Double depositoLongitud,
                                    @Value("${logistica.deposito.direccion:Deposito UTN Solidaria}") String depositoDireccion) {
        this.planificadorRutasClient = planificadorRutasClient;
        this.planificadorRutasHelper = planificadorRutasHelper;
        this.deposito = new WarehousePlanificacion(depositoLatitud, depositoLongitud, depositoDireccion);
    }

    @Override
    public String solicitarPlanificacion(List<Camion> camiones, List<Entrega> entregas) {
        String requestId = generarRequestId();
        this.planificadorRutasClient.solicitarPlanificacion(
                planificadorRutasHelper.toPlanRouteRequestDto(
                        requestId,
                        ventanaOperativaDiaSiguiente(),
                        deposito,
                        entregas,
                        camiones
                )
        );
        return requestId;
    }

    @Override
    public EstadoSolicitudPlanificacion consultarEstado(String requestId) {
        GetRouteStatusResponseDto response = this.planificadorRutasClient.consultarEstado(requestId);
        return planificadorRutasHelper.toEstadoSolicitudPlanificacion(requestId, response);
    }

    public DatosRutasPlanificadas adaptarDatosRutasPlanificadas(PlanningResultDto resultado) {
        return planificadorRutasHelper.toDatosRutasPlanificadas(resultado);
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
}
