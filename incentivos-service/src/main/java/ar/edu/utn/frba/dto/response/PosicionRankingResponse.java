package ar.edu.utn.frba.dto.response;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;

public record PosicionRankingResponse(
    Long donanteId,
    String nombre,
    int posicion,
    int misionesCumplidasEnPeriodo,
    CategoriaDonante categoriaAlCierre
) {
}
