package ar.edu.utn.frba.frontend.dto;

import java.util.Date;
import java.util.UUID;

public record DonantePersonaDTO(
        UUID id,
        String tipoDonante,
        String nombre,
        String apellido,
        Date edad,
        String dni,
        MedioContactoDTO email,
        DireccionDTO direccion
) {
}
