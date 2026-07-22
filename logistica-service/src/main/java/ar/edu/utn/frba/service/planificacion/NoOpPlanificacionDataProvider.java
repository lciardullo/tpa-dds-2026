package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnMissingBean(PlanificacionDataProvider.class)
public class NoOpPlanificacionDataProvider implements PlanificacionDataProvider {

    @Override
    public List<Entrega> obtenerDonacionesAsignadasParaPlanificar() {
        return List.of();
    }

    @Override
    public List<Camion> obtenerCamionesDisponibles() {
        return List.of();
    }
}
