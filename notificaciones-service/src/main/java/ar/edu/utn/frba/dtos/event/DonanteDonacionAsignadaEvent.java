package ar.edu.utn.frba.dtos.event;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record DonanteDonacionAsignadaEvent(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        String tipo,
        String detalle
) {
}
