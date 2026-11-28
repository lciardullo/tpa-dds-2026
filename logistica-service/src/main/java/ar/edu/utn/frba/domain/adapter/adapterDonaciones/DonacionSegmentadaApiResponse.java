package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

public record DonacionSegmentadaApiResponse(
        Long id,
        Long idDonacion,
        BienDonadoSegmentadoApiResponse bienDonado
) {
    public record BienDonadoSegmentadoApiResponse(String descripcion) {}
}
