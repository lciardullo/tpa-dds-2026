package ar.edu.utn.frba.dtos.donacion;

import java.util.List;
import java.util.UUID;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;

public record DonacionResponse(
        Long id,
        UUID idDonante,
        TipoDonante tipoDonante,
        String descripcion,
        List<BienDonadoResponse> bienesDonados
) {
}
