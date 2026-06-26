package ar.edu.utn.frba.dtos.donacion;

public record DonacionAsignadaResponse(
        Long id,
        Long idDonacion,
        BienDonadoResponse bienDonado,
        String direccionEntidad
) {}