package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;

import java.util.List;
import java.util.UUID;

public interface PlanificacionRutas {

    void solicitarPlanificacion(String requestId, List<Camion> camiones, List<Entrega> entregas);

    default String solicitarPlanificacion(List<Camion> camiones, List<Entrega> entregas) {
        String requestId = UUID.randomUUID().toString();
        solicitarPlanificacion(requestId, camiones, entregas);
        return requestId;
    }

    EstadoSolicitudPlanificacion consultarEstado(String requestId);
}
