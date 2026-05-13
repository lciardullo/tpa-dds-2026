package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

import java.util.Date;

public record DonantePersonaResponse(
        String nombre,
        String apellido,
        Date edad,
        String dni,
        MedioContacto email
) {
}
