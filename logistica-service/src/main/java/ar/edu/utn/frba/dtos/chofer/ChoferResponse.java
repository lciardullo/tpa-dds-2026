package ar.edu.utn.frba.dtos.chofer;

public record ChoferResponse(
        Long id,
        String nombre,
        String apellido,
        String dni,
        String telefono,
        boolean activo
) {
}
