package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.Genero;

import java.util.Date;

public record DonantePersonaCreateRequest(
    String nombre,
    String apellido,
    DireccionRequest direccion,
    String dni,
    Date edad,
    Genero genero,
    MedioContactoRequest email
) {
}
