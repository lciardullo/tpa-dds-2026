package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

public record DonanteResponse(
    Long id,
    String razonSocial,
    MedioContacto medioContacto
) {
}
