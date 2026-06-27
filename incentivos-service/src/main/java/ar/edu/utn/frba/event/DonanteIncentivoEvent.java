package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record DonanteIncentivoEvent(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        String tipo,
        String detalle
) {
}
