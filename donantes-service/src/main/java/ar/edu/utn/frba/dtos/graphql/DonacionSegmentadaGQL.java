package ar.edu.utn.frba.dtos.graphql;

import java.util.List;

public record DonacionSegmentadaGQL(
    Long id,
    Long idDonacion,
    String descripcion,
    String donanteId,
    String donanteNombre,
    String categoria,
    String subcategoria,
    Double cantidad,
    String unidad,
    Double pesoKg,
    Double volumenM3,
    String fechaVencimiento,
    String estadoArticulo,
    String entidadBeneficiaria,
    String estadoActual,
    List<CambioEstadoGQL> historialEstados
) {
  public record CambioEstadoGQL(
      String estado,
      String fechaHora,
      String justificacion
  ) {}
}