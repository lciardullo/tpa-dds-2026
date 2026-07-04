package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record DonantePerfilSyncRequest(
        Long donanteId,
        String nombre,
        String tipoDonante,
        MedioContacto medioPreferido
) {
}
