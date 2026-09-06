package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;

import java.util.Date;
import java.util.UUID;

public record DonantePersonaUpdateRequest(
        UUID id,
        String nombre,
        String apellido,
        DireccionRequest direccion,
        String dni,
        Date edad,
        Genero genero,
        MedioContactoRequest email
) {}
