package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;

import java.util.List;

public interface PlanificacionDataProvider {

    List<DeliveryPlanificacion> obtenerDonacionesAsignadasParaPlanificar();

    List<TruckPlanificacion> obtenerCamionesDisponibles();
}
