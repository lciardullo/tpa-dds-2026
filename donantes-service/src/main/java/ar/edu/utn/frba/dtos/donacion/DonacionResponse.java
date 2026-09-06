package ar.edu.utn.frba.dtos.donacion;

import java.util.List;
import java.util.UUID;

public record DonacionResponse(
        Long id,
        UUID idDonante,
        String descripcion,
        List<BienDonadoResponse> bienesDonados
) {
}
