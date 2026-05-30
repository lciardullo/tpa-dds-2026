package ar.edu.utn.frba.dto.request;

public record MisionCreateRequest(
        String tipo,
        String nombre,
        String descripcion,
        String categoria,
        Integer orden,
        Integer objetivo,
        Boolean activa,
        InsigniaCreateRequest insignia
) {
}
