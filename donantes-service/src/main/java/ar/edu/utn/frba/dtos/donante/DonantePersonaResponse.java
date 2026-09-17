package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;

import java.util.Date;
import java.util.UUID;

public record DonantePersonaResponse(
        UUID id,
        TipoDonante tipoDonante,
        String nombre,
        String apellido,
        Date edad,
        String dni,
        MedioContactoResponse email,
        DireccionResponse direccion
) {
}
