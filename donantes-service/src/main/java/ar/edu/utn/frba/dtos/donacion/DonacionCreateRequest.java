package ar.edu.utn.frba.dtos.donacion;

import java.util.List;

public record DonacionCreateRequest(
        long idDonante,
        String descripcion,
        List<BienDonadoRequest> bienesDonados
) {
}
