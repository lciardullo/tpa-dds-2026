package ar.edu.utn.frba.dtos.donacion;

public record DonacionSegmentadaResponse(
    Long id,
    Long idDonacion,
    BienDonadoResponse bienDonado
) {
}
