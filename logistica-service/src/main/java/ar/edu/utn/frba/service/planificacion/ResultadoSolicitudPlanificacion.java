package ar.edu.utn.frba.service.planificacion;

import java.util.List;

public record ResultadoSolicitudPlanificacion(
        List<String> requestIds,
        String motivo
) {
    public static ResultadoSolicitudPlanificacion sinSolicitudes(String motivo) {
        return new ResultadoSolicitudPlanificacion(List.of(), motivo);
    }
}
