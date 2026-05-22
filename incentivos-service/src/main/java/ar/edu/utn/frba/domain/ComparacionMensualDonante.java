package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ComparacionMensualDonante {

    private Long id;
    private Periodo mesActual;
    private Periodo mesAnterior;
    private int diferenciaDonaciones;
    private BigDecimal diferenciaImpacto;
    private BigDecimal variacionPorcentualDonaciones;
    private BigDecimal variacionPorcentualImpacto;
}
