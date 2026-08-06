package ar.edu.utn.frba.dtos.Necesidad;
public record NecesidadExtraordinariaUpdateRequest(long id, Long subCategoriaId,
        String descripcion, Double cantRequerida) {}
