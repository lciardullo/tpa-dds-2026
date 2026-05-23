package ar.edu.utn.frba.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PosicionRankingActivo {

    private Long id;
    private int posicion;
    private Long donanteId;
    private String nombreUsuario;
    private int totalDonaciones;
    private BigDecimal impactoAcumulado;
}
