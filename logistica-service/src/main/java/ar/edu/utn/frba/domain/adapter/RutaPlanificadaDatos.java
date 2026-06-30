package ar.edu.utn.frba.domain.adapter;

import lombok.Getter;

import java.util.List;

@Getter
public class RutaPlanificadaDatos {

    private final Long camionId;
    private final List<Long> entregasIds;

    public RutaPlanificadaDatos(Long camionId, List<Long> entregasIds) {
        this.camionId = camionId;
        this.entregasIds = entregasIds == null ? List.of() : List.copyOf(entregasIds);
    }
}
