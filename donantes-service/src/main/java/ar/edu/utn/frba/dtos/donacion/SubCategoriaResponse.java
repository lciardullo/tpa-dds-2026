package ar.edu.utn.frba.dtos.donacion;

public record SubCategoriaResponse(
        String nombre,
        Boolean requiereEstado,
        Boolean esPerecedero
) {
}

