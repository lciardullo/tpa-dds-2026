package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class IndicadorImpacto {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal valor;
    private String unidad;
    private LocalDateTime calculadoEn;
}
