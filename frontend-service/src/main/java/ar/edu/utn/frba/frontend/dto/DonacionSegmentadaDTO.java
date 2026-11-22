package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionSegmentadaDTO(Long id, Long idDonacion, UUID idDonante,
        DonacionDTO.BienDonadoDTO bienDonado, String estado, Long idEntidadBeneficiaria,
        String nombreDonante, String nombreEntidad) {
    public DonacionSegmentadaDTO(Long id, Long idDonacion, UUID idDonante,
            DonacionDTO.BienDonadoDTO bienDonado, String estado, Long idEntidadBeneficiaria) {
        this(id, idDonacion, idDonante, bienDonado, estado, idEntidadBeneficiaria, null, null);
    }
}
