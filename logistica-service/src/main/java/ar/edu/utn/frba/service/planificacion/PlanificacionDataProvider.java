package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.dtos.planRoute.DeliveryDto;
import ar.edu.utn.frba.dtos.planRoute.TruckDto;

import java.util.List;

public interface PlanificacionDataProvider {

    List<DeliveryDto> obtenerDonacionesAsignadasParaPlanificar();

    List<TruckDto> obtenerCamionesDisponibles();
}
