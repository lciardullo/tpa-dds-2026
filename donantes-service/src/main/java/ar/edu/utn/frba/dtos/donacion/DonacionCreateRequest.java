package ar.edu.utn.frba.dtos.donacion;

import java.util.List;
import java.util.UUID;

public record DonacionCreateRequest(
        UUID idDonante,
        String descripcion,
        List<BienDonadoRequest> bienesDonados
) {
}
