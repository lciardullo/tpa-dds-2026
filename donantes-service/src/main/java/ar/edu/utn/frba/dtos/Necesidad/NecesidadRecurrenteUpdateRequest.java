package ar.edu.utn.frba.dtos.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
public record NecesidadRecurrenteUpdateRequest(long id, Long subCategoriaId,
        String descripcion, Double cantRequerida, Frecuencia frecuencia) {}
