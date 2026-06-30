package ar.edu.utn.frba.repositories.planificacion.imp;

import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashSet;
import java.util.Set;

@Repository
public class SolicitudPlanificacionPendienteRepositoryImp implements SolicitudPlanificacionPendienteRepository {

    private final Set<String> requestIdsPendientes = new LinkedHashSet<>();

    @Override
    public void save(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            requestIdsPendientes.add(requestId);
        }
    }

    @Override
    public void deleteByRequestId(String requestId) {
        requestIdsPendientes.remove(requestId);
    }

    @Override
    public Set<String> findAllRequestIds() {
        return new LinkedHashSet<>(requestIdsPendientes);
    }
}
