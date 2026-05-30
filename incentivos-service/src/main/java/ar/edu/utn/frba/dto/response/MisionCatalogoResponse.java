package ar.edu.utn.frba.dto.response;

public record MisionCatalogoResponse(
        Long id,
        String tipo,
        String nombre,
        String descripcion,
        String categoria,
        Integer orden,
        Integer objetivo,
        Boolean activa,
        InsigniaResponse insignia
) {
}
