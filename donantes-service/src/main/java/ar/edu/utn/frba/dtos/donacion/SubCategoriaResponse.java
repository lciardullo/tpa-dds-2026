package ar.edu.utn.frba.dtos.donacion;
import ar.edu.utn.frba.dtos.categoria.CategoriaSummaryResponse;
public record SubCategoriaResponse(Long id, String nombre, CategoriaSummaryResponse categoria) {}
