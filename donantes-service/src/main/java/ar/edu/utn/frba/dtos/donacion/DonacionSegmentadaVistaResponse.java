package ar.edu.utn.frba.dtos.donacion;

import java.util.UUID;

public record DonacionSegmentadaVistaResponse(Long id, Long idDonacion, UUID idDonante,
        BienDonadoResponse bienDonado, String estado, Long idEntidadBeneficiaria,
        String nombreDonante, String nombreEntidad) {
    public DonacionSegmentadaVistaResponse(Long id, Long idDonacion, UUID idDonante,
            BienDonadoResponse bienDonado, String estado, Long idEntidadBeneficiaria) {
        this(id, idDonacion, idDonante, bienDonado, estado, idEntidadBeneficiaria, null, null);
    }
}
