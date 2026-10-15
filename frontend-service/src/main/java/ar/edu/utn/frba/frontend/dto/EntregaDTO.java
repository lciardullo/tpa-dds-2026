package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaDTO(
        Long id,
        String estado,
        LocalDateTime fechaEntrega,
        EntidadEntregaDTO entidadBeneficiaria,
        DonacionEntregaDTO donacion,
        Long idDonacionSegmentada,
        java.util.List<String> fotos,
        boolean fotosPublicas) {
    public EntregaDTO(Long id, String estado, LocalDateTime fechaEntrega, EntidadEntregaDTO entidadBeneficiaria,
            DonacionEntregaDTO donacion, Long idDonacionSegmentada) {
        this(id, estado, fechaEntrega, entidadBeneficiaria, donacion, idDonacionSegmentada, java.util.List.of(), false);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadEntregaDTO(Long id, String razonSocial, DireccionDTO direccion) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonacionEntregaDTO(Long id, String descripcion, DonanteEntregaDTO donante) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonanteEntregaDTO(java.util.UUID id, String razonSocial) {
    }
}
