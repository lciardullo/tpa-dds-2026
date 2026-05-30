package ar.edu.utn.frba.dtos.donacion;

import java.util.List;

public record DonacionUpdateRequest(
        long id,
        String descripcion,
        List<BienDonadoRequest> bienesDonados
) {
}
