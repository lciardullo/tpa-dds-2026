package ar.edu.utn.frba.frontend.dto;

// Body de POST /api/v1/necesidades/recurrentes (donantes-service). frecuencia: DIARIO, SEMANAL, MENSUAL o ANUAL.
public record NecesidadRecurrenteCreateDTO(
        Long idEntidadBeneficiaria,
        Long subCategoriaId,
        String descripcion,
        Double cantRequerida,
        String frecuencia) {
}
