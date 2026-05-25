package ar.edu.utn.frba.dto.request;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record DonanteSyncRequest(
        Long donanteId,
        String nombre,
        String tipoDonante,
        MedioContacto medioPreferido
) {
}
