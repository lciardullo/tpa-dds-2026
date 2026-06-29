package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.client.planificador.PlanificadorRutasClient;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.integration.planificador.dto.DeliveryDto;
import ar.edu.utn.frba.integration.planificador.dto.GetRouteStatusResponseDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanRouteRequestDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.integration.planificador.dto.RouteResultDto;
import ar.edu.utn.frba.integration.planificador.dto.StopDto;
import ar.edu.utn.frba.integration.planificador.dto.TimeWindowDto;
import ar.edu.utn.frba.integration.planificador.dto.TruckDto;
import ar.edu.utn.frba.integration.planificador.dto.WarehouseDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

@Component
public class PlanificadorRutasAdapter implements PlanificacionRutas {

    private final PlanificadorRutasClient planificadorRutasClient;

    public PlanificadorRutasAdapter(PlanificadorRutasClient planificadorRutasClient) {
        this.planificadorRutasClient = planificadorRutasClient;
    }

    @Override
    public void solicitarPlanificacion(SolicitudPlanificacionRutas solicitud) {
        PlanRouteRequestDto request = new PlanRouteRequestDto(
                solicitud.requestId(),
                new TimeWindowDto(
                        solicitud.timeWindow().start(),
                        solicitud.timeWindow().end()
                ),
                new WarehouseDto(
                        solicitud.warehouse().latitude(),
                        solicitud.warehouse().longitude(),
                        solicitud.warehouse().address()
                ),
                solicitud.deliveries().stream()
                        .map(delivery -> new DeliveryDto(
                                delivery.deliveryCode(),
                                delivery.latitude(),
                                delivery.longitude(),
                                delivery.address(),
                                delivery.weightKg(),
                                delivery.volumeM3()
                        ))
                        .toList(),
                solicitud.trucks().stream()
                        .map(truck -> new TruckDto(
                                truck.truckId(),
                                truck.weightCapacityKg(),
                                truck.volumeCapacityM3()
                        ))
                        .toList()
        );
        this.planificadorRutasClient.solicitarPlanificacion(request);
    }

    @Override
    public EstadoSolicitudPlanificacion consultarEstado(String requestId) {
        GetRouteStatusResponseDto response = this.planificadorRutasClient.consultarEstado(requestId);
        if (response == null) {
            return new EstadoSolicitudPlanificacion(requestId, "UNKNOWN", new ResultadoPlanificacion(), "Sin respuesta del planificador");
        }
        String error = response.error() == null ? null : response.error().message();
        return new EstadoSolicitudPlanificacion(
                response.requestId(),
                response.status(),
                adaptarResultado(response.result()),
                error
        );
    }

    @Override
    public ResultadoPlanificacion adaptarResultado(PlanningResultDto resultado) {
        ResultadoPlanificacion resultadoPlanificacion = new ResultadoPlanificacion();
        if (resultado == null || resultado.routes() == null) {
            return resultadoPlanificacion;
        }

        resultado.routes().stream()
                .map(this::toRutaPlanificada)
                .forEach(resultadoPlanificacion::agregarRutaPlanificada);

        return resultadoPlanificacion;
    }

    private RutaPlanificada toRutaPlanificada(RouteResultDto routeResult) {
        RutaPlanificada rutaPlanificada = new RutaPlanificada();
        rutaPlanificada.setDescripcion("Ruta planificada " + routeResult.assignedRouteId());
        rutaPlanificada.setCamionId(parseLong(routeResult.truckId()));
        rutaPlanificada.setChoferId(null);
        rutaPlanificada.setEntregas(toEntregas(routeResult.stops()));
        rutaPlanificada.setFechaInicio(null);
        rutaPlanificada.setFechaFin(null);
        rutaPlanificada.setEstado(EstadoRuta.PENDIENTE);
        return rutaPlanificada;
    }

    private List<Entrega> toEntregas(List<StopDto> stops) {
        if (stops == null) {
            return List.of();
        }

        return stops.stream()
                .filter(Objects::nonNull)
                .map(this::toEntrega)
                .toList();
    }

    private Entrega toEntrega(StopDto stop) {
        return new Entrega(
                parseLong(stop.deliveryCode()),
                null,
                null,
                null,
                0,
                0,
                EstadoEntrega.PENDIENTE,
                null,
                null,
                false
        );
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Long.parseLong(value);
    }
}
