package ar.edu.utn.frba.repositories.planificacion.Interface;

import java.util.Set;

public interface SolicitudPlanificacionPendienteRepository {

    void save(String requestId);

    void deleteByRequestId(String requestId);

    Set<String> findAllRequestIds();

    boolean claimByRequestId(String requestId);

    void releaseClaim(String requestId);
}
