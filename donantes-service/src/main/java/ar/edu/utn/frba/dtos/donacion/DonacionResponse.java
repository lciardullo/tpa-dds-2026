package ar.edu.utn.frba.dtos.donacion;

import java.util.List;

public record DonacionResponse(
        Long id,
        Long idDonante,
        String descripcion,
        List<BienDonadoResponse> bienesDonados
) {
}
