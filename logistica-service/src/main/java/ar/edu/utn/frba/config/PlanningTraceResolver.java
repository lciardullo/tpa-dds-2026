package ar.edu.utn.frba.config;

import ar.edu.utn.frba.observability.OperationContextResolver;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import org.springframework.stereotype.Component;

/** Links callbacks and polling to the original request after HTTP connections have closed. */
@Component
public class PlanningTraceResolver implements OperationContextResolver {
    private final SolicitudPlanificacionPendienteRepository repository;
    public PlanningTraceResolver(SolicitudPlanificacionPendienteRepository repository) { this.repository = repository; }
    public String traceParent(Object target, String method, Object[] arguments) {
        String type = target.getClass().getSimpleName();
        if (!(type.equals("ProcesamientoResultadoPlanificacionService") || type.equals("PlanificadorRutasClient"))
                || !(method.startsWith("procesarResultado") || method.equals("consultarEstado"))
                || arguments.length == 0 || !(arguments[0] instanceof String requestId)) return null;
        var observation = repository.observationByRequestId(requestId);
        return observation == null ? null : observation.traceParent();
    }
}
