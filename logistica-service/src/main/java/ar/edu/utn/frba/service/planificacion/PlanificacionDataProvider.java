package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;

import java.util.List;

public interface PlanificacionDataProvider {

    List<Entrega> obtenerDonacionesAsignadasParaPlanificar();

    List<Camion> obtenerCamionesDisponibles();
}
