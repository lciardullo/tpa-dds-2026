package ar.edu.utn.frba.dto.response;

public record MisionResponse(
    Long id,
    String nombre,
    String descripcion,

    int progresoActual,
    int objetivo,

    String estado
){}