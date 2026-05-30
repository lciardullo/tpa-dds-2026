package ar.edu.utn.frba.dtos.donacion;

public record DonacionSegmentadaUpdateRequest(
        Long id,
        Long idDonacion,
        BienDonadoResponse bienDonado
) {
}
