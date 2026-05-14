package ar.edu.utn.frba.dtos.donacion;

import java.util.List;

public record DonacionResponse(
        Long id,
        String descripcion,
        List<BienDonadoResponse> bienesDonados
) {
}
