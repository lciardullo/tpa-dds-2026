package ar.edu.utn.frba.dtos.donacion;

public record SubCategoriaRequest(
        String nombre,
        Boolean requiereEstado,
        Boolean esPerecedero
) {
}

