package ar.edu.utn.frba.dtos.donante;

import java.util.Date;

public record DonantePersonaResponse(
        String nombre,
        String apellido,
        Date edad,
        String dni,
        MedioContactoResponse email,
        DireccionResponse direccion
) {
}
