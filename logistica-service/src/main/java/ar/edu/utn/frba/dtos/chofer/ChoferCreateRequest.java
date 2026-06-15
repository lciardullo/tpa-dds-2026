package ar.edu.utn.frba.dtos.chofer;

public record ChoferCreateRequest(
        String nombre,
        String apellido,
        String dni,
        String telefono
) {
}
