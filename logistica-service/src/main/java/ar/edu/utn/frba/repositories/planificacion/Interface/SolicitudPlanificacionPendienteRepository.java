package ar.edu.utn.frba.repositories.planificacion.Interface;

import java.util.Set;

public interface SolicitudPlanificacionPendienteRepository {

    record Observation(String traceParent, java.time.Instant createdAt) {}
    default Observation observationByRequestId(String requestId) { return null; }

    void save(String requestId);

    void deleteByRequestId(String requestId);

    Set<String> findAllRequestIds();

    boolean claimByRequestId(String requestId);

    void releaseClaim(String requestId);
}
