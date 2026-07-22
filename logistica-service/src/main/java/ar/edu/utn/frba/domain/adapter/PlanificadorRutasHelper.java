package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.integration.planificador.dto.DeliveryDto;
import ar.edu.utn.frba.integration.planificador.dto.GetRouteStatusResponseDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanRouteRequestDto;
import ar.edu.utn.frba.integration.planificador.dto.PlanningResultDto;
import ar.edu.utn.frba.integration.planificador.dto.StopDto;
import ar.edu.utn.frba.integration.planificador.dto.TimeWindowDto;
import ar.edu.utn.frba.integration.planificador.dto.TruckDto;
import ar.edu.utn.frba.integration.planificador.dto.WarehouseDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class PlanificadorRutasHelper {

    public PlanRouteRequestDto toPlanRouteRequestDto(String requestId,
                                                     ar.edu.utn.frba.domain.adapter.model.TimeWindowPlanificacion timeWindow,
                                                     ar.edu.utn.frba.domain.adapter.model.WarehousePlanificacion warehouse,
                                                     List<Entrega> entregas,
                                                     List<Camion> camiones) {
        return new PlanRouteRequestDto(
                requestId,
                new TimeWindowDto(
                        timeWindow.getStart(),
                        timeWindow.getEnd()
                ),
                new WarehouseDto(
                        warehouse.getLatitude(),
                        warehouse.getLongitude(),
                        warehouse.getAddress()
                ),
                entregas.stream()
                        .map(this::toDeliveryDto)
                        .toList(),
                camiones.stream()
                        .map(this::toTruckDto)
                        .toList()
        );
    }

    private DeliveryDto toDeliveryDto(Entrega entrega) {
        Direccion direccion = entrega.getDireccion();
        return new DeliveryDto(
                entrega.getId() == null ? null : entrega.getId().toString(),
                direccion == null ? null : direccion.getLatitud(),
                direccion == null ? null : direccion.getLongitud(),
                formatDireccion(direccion),
                entrega.getPesoKg(),
                entrega.getVolumenM3()
        );
    }

    private TruckDto toTruckDto(Camion camion) {
        return new TruckDto(
                camion.getId() == null ? null : camion.getId().toString(),
                (double) camion.getCapacidadCargaKg(),
                (double) camion.getCapacidadVolumenM3()
        );
    }

    private String formatDireccion(Direccion direccion) {
        if (direccion == null) {
            return null;
        }
        return String.join(", ",
                direccion.getCalle() + " " + direccion.getNumero(),
                direccion.getCiudad(),
                direccion.getProvincia());
    }

    public EstadoSolicitudPlanificacion toEstadoSolicitudPlanificacion(String requestId, GetRouteStatusResponseDto response) {
        if (response == null) {
            return new EstadoSolicitudPlanificacion(requestId, "UNKNOWN", new DatosRutasPlanificadas(List.of()), "Sin respuesta del planificador");
        }

        String error = response.error() == null ? null : response.error().message();
        return new EstadoSolicitudPlanificacion(
                response.requestId(),
                response.status(),
                toDatosRutasPlanificadas(response.result()),
                error
        );
    }

    public DatosRutasPlanificadas toDatosRutasPlanificadas(PlanningResultDto resultado) {
        if (resultado == null || resultado.routes() == null) {
            return new DatosRutasPlanificadas(List.of());
        }

        return new DatosRutasPlanificadas(resultado.routes().stream()
                .map(routeResult -> new RutaPlanificadaDatos(
                        parseLong(routeResult.truckId()),
                        toEntregasIds(routeResult.stops())
                ))
                .toList());
    }

    private List<Long> toEntregasIds(List<StopDto> stops) {
        if (stops == null || stops.isEmpty()) {
            return List.of();
        }

        return stops.stream()
                .filter(Objects::nonNull)
                .map(stop -> parseLong(stop.deliveryCode()))
                .filter(Objects::nonNull)
                .toList();
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
