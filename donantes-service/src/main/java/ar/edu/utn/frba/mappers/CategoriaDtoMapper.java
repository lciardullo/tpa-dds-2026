package ar.edu.utn.frba.mappers;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.dtos.categoria.*;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;

public final class CategoriaDtoMapper {
    private CategoriaDtoMapper() {}
    public static CategoriaSummaryResponse toSummary(Categoria categoria) {
        return new CategoriaSummaryResponse(categoria.getId(), categoria.getNombre(),
                categoria.isRequiereEstado(), categoria.isRequiereFechaVencimiento());
    }
    public static SubCategoriaResponse toResponse(SubCategoria subCategoria) {
        return new SubCategoriaResponse(subCategoria.getId(), subCategoria.getNombre(),
                toSummary(subCategoria.getCategoria()));
    }
    public static CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre(),
                categoria.isRequiereEstado(), categoria.isRequiereFechaVencimiento(),
                categoria.getSubCategorias().stream()
                        .map(sub -> new SubCategoriaSummaryResponse(sub.getId(), sub.getNombre())).toList());
    }
}
