package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import java.util.UUID;

public record DonantePerfilSyncRequest(
        UUID donanteId,
        String nombre,
        String tipoDonante,
        MedioContacto medioPreferido
) {
}
