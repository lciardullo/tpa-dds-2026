package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

public record Donante(
        Long id,
        String nombre,
        MedioContacto medioContacto
) {
}
