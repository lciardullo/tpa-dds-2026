package ar.edu.utn.frba.frontend.dto;

import java.time.LocalDate;

// Body de POST /api/v1/donantes/personas (donantes-service). tipo y genero van como texto del enum del back.
public record DonantePersonaCreateDTO(
        String nombre,
        String apellido,
        DireccionDTO direccion,
        String dni,
        LocalDate edad,
        String genero,
        MedioContactoDTO email) {
}
