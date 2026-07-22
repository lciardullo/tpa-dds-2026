package ar.edu.utn.frba.dtos.chofer;

public record ChoferUpdateRequest(
        Long id,
        String nombre,
        String apellido,
        String dni,
        String telefono
) {
}
