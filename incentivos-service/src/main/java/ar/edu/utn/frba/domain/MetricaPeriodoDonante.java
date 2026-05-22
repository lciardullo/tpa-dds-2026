package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MetricaPeriodoDonante {

    private Long id;
    private Periodo periodo;
    private int cantidadDonaciones;
    private int cantidadOrganizacionesAyudadas;
    private int cantidadCategoriasDonadas;
    private int cantidadBienesDonados;
    private BigDecimal impactoGenerado;
}
