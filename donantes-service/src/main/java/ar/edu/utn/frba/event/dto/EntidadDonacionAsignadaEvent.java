package ar.edu.utn.frba.event.dto;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record EntidadDonacionAsignadaEvent(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        String tipo,
        String detalle
) {
}
