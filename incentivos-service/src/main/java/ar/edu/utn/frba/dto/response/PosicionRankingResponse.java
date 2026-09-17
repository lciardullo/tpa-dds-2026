package ar.edu.utn.frba.dto.response;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import java.util.UUID;

public record PosicionRankingResponse(
    UUID donanteId,
    String nombre,
    int posicion,
    int misionesCumplidasEnPeriodo,
    CategoriaDonante categoriaAlCierre
) {
}
