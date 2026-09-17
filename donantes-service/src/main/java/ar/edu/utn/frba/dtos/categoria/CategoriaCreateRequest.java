package ar.edu.utn.frba.dtos.categoria;
public record CategoriaCreateRequest(String nombre, boolean requiereEstado,
                                     boolean requiereFechaVencimiento) {}
