package ar.edu.utn.frba.dtos.categoria;
public record CategoriaSummaryResponse(Long id, String nombre, boolean requiereEstado,
                                       boolean requiereFechaVencimiento) {}
