package ar.edu.utn.frba.dto.request;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import java.util.UUID;

public record DonanteSyncRequest(
        UUID donanteId,
        String nombre,
        String tipoDonante,
        MedioContacto medioPreferido
) {
}
