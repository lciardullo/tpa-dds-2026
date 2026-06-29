package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TimeWindowPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.WarehousePlanificacion;

import java.util.List;

public record SolicitudPlanificacionRutas(
        String requestId,
        TimeWindowPlanificacion timeWindow,
        WarehousePlanificacion warehouse,
        List<DeliveryPlanificacion> deliveries,
        List<TruckPlanificacion> trucks
) {
}
