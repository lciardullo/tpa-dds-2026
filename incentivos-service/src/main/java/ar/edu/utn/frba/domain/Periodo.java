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
}
