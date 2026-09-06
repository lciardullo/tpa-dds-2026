package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

import java.util.UUID;

public record Donante(
        UUID id,
        String nombre,
        MedioContacto medioContacto
) {
}
