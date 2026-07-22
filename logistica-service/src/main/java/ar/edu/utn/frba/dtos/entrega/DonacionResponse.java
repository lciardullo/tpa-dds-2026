package ar.edu.utn.frba.dtos.entrega;

public record DonacionResponse(
        Long id,
        String descripcion,
        DonanteResponse donante
) {
}
