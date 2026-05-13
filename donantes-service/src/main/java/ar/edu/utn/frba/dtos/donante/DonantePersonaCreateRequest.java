package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

import java.util.Date;

public record DonantePersonaCreateRequest(
    String nombre,
    String apellido,
    Direccion direccion,
    String dni,
    Date edad,
    Genero genero,
    MedioContacto email
) {
}
