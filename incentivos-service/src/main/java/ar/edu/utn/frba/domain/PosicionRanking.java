package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PosicionRanking {

    private Long id;
    private int posicion;
    private Long donanteId;
    private String nombreUsuario;
    private int misionesCumplidasEnPeriodo;
    private CategoriaDonante categoriaAlCierre;

    public PosicionRanking() {
    }

    public PosicionRanking(
            int posicion,
            Long donanteId,
            String nombreUsuario,
            int misionesCumplidasEnPeriodo,
            CategoriaDonante categoriaAlCierre
    ) {
        this.posicion = posicion;
        this.donanteId = donanteId;
        this.nombreUsuario = nombreUsuario;
        this.misionesCumplidasEnPeriodo = misionesCumplidasEnPeriodo;
        this.categoriaAlCierre = categoriaAlCierre;
    }
}
