package ar.edu.utn.frba.service.planificacion;

import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class SolicitudesPlanificacionPendientesService {

    private final Set<String> requestIdsPendientes = new LinkedHashSet<>();

    public void registrar(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            requestIdsPendientes.add(requestId);
        }
    }

    public void completar(String requestId) {
        requestIdsPendientes.remove(requestId);
    }

    public Set<String> listarPendientes() {
        return new LinkedHashSet<>(requestIdsPendientes);
    }
}
