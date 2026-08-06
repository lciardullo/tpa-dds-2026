package ar.edu.utn.frba.dtos.categoria;
import java.util.List;
public record CategoriaResponse(Long id, String nombre, boolean requiereEstado,
                                boolean requiereFechaVencimiento,
                                List<SubCategoriaSummaryResponse> subCategorias) {}
