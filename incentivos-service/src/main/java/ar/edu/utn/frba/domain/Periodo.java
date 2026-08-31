package ar.edu.utn.frba.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Embeddable
@NoArgsConstructor
public class Periodo {

    @Column(name = "periodo_anio", nullable = false)
    private int anio;

    @Column(name = "periodo_mes", nullable = false)
    private int mes;

    @Column(name = "periodo_fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "periodo_fecha_fin", nullable = false)
    private LocalDate fechaFin;


    public Periodo(int anio, int mes, LocalDate fechaInicio, LocalDate fechaFin) {
        this.anio = anio;
        this.mes = mes;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
}
