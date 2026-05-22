package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PosicionRankingMensual {

    private Long id;
    private int posicion;
    private Long donanteId;
    private String nombreUsuario;
    private int misionesCumplidasEnPeriodo;
    private CategoriaDonante categoriaAlCierre;
}
