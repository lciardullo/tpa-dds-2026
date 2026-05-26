package ar.edu.utn.frba.dto.request;

public record InsigniaCreateRequest(
        String nombre,
        String descripcion,
        String imagenBaseUrl
) {
}
