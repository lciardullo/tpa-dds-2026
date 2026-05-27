package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class Periodo {

    private int anio;
    private int mes;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public Periodo() {
    }

    public Periodo(int anio, int mes, LocalDate fechaInicio, LocalDate fechaFin) {
        this.anio = anio;
        this.mes = mes;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
}
