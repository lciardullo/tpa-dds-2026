package ar.edu.utn.frba.frontend.dto;

// Body de POST /api/v1/necesidades/extraordinarias (donantes-service).
public record NecesidadExtraordinariaCreateDTO(
        Long idEntidadBeneficiaria,
        Long subCategoriaId,
        String descripcion,
        Double cantRequerida) {
}
