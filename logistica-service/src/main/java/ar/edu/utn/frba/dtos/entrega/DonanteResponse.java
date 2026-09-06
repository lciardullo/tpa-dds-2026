package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

import java.util.UUID;

public record DonanteResponse(
    UUID id,
    String razonSocial,
    MedioContacto medioContacto
) {
}
