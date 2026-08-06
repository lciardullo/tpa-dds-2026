package ar.edu.utn.frba.dtos.Necesidad;
public record NecesidadExtraordinariaCreateRequest(Long idEntidadBeneficiaria,
        Long subCategoriaId, String descripcion, Double cantRequerida) {}
