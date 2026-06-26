package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.dtos.planRoute.DeliveryDto;
import ar.edu.utn.frba.dtos.planRoute.TruckDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnMissingBean(PlanificacionDataProvider.class)
public class NoOpPlanificacionDataProvider implements PlanificacionDataProvider {

    @Override
    public List<DeliveryDto> obtenerDonacionesAsignadasParaPlanificar() {
        return List.of();
    }

    @Override
    public List<TruckDto> obtenerCamionesDisponibles() {
        return List.of();
    }
}
