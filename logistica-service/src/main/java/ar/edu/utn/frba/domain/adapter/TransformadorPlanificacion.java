package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransformadorPlanificacion {

    public List<RutaPlanificada> transformar(List<CamionEntregaPlanificada> asignaciones) {
        if (asignaciones == null || asignaciones.isEmpty()) {
            return List.of();
        }

        return asignaciones.stream()
                .map(this::toRutaPlanificada)
                .toList();
    }

    private RutaPlanificada toRutaPlanificada(CamionEntregaPlanificada asignacion) {
        RutaPlanificada rutaPlanificada = new RutaPlanificada(
                asignacion.getCamion(),
                asignacion.getEntregas()
        );
        rutaPlanificada.setDescripcion("Ruta planificada camion " + asignacion.getCamion().getId());
        return rutaPlanificada;
    }
}
