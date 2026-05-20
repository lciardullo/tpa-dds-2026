package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ResultadoAsignacion {
    private EntidadBeneficiaria entidad;
    private BigDecimal puntuacion;

    public ResultadoAsignacion(EntidadBeneficiaria entidad, BigDecimal puntuacion) {
        this.entidad= entidad;
        this.puntuacion= puntuacion;
    }
}
