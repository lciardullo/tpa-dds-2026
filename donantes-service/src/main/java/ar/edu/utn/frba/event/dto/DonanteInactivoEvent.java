package ar.edu.utn.frba.event.dto;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record DonanteInactivoEvent(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        Integer diasInactividad
) {
}
