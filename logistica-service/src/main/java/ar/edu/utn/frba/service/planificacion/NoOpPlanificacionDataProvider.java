package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnMissingBean(PlanificacionDataProvider.class)
public class NoOpPlanificacionDataProvider implements PlanificacionDataProvider {

    @Override
    public List<DeliveryPlanificacion> obtenerDonacionesAsignadasParaPlanificar() {
        return List.of();
    }

    @Override
    public List<TruckPlanificacion> obtenerCamionesDisponibles() {
        return List.of();
    }
}
