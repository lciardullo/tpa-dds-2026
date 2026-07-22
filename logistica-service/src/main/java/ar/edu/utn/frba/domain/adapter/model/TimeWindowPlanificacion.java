package ar.edu.utn.frba.domain.adapter.model;

import lombok.Getter;

@Getter
public class TimeWindowPlanificacion {

    private final String start;
    private final String end;

    public TimeWindowPlanificacion(String start, String end) {
        this.start = start;
        this.end = end;
    }
}
