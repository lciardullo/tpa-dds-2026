package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;

import java.time.LocalDateTime;

public record EntregaResponse(
        Long id,
        DireccionResponse direccion,
        double pesoKg,
        double volumenM3,
        EstadoEntrega estado,
        LocalDateTime fechaEntrega,
        boolean replanificable,
        EntidadBeneficiariaResponse entidadBeneficiaria,
        DonacionResponse donacion,
        Long idDonacionSegmentada,
        java.util.List<String> fotos,
        boolean fotosPublicas,
        String comprobanteUrl,
        boolean recepcionConfirmada,
        String motivoRevision
) {
    public EntregaResponse(Long id, DireccionResponse direccion, double pesoKg, double volumenM3, EstadoEntrega estado,
            LocalDateTime fechaEntrega, boolean replanificable, EntidadBeneficiariaResponse entidadBeneficiaria,
            DonacionResponse donacion, Long idDonacionSegmentada, java.util.List<String> fotos,
            boolean fotosPublicas, String comprobanteUrl, boolean recepcionConfirmada) {
        this(id, direccion, pesoKg, volumenM3, estado, fechaEntrega, replanificable, entidadBeneficiaria, donacion,
                idDonacionSegmentada, fotos, fotosPublicas, comprobanteUrl, recepcionConfirmada, null);
    }
    public EntregaResponse(Long id, DireccionResponse direccion, double pesoKg, double volumenM3, EstadoEntrega estado,
            LocalDateTime fechaEntrega, boolean replanificable, EntidadBeneficiariaResponse entidadBeneficiaria,
            DonacionResponse donacion, Long idDonacionSegmentada, java.util.List<String> fotos,
            boolean fotosPublicas, String comprobanteUrl) {
        this(id, direccion, pesoKg, volumenM3, estado, fechaEntrega, replanificable, entidadBeneficiaria, donacion,
                idDonacionSegmentada, fotos, fotosPublicas, comprobanteUrl, false);
    }
    public EntregaResponse(Long id, DireccionResponse direccion, double pesoKg, double volumenM3, EstadoEntrega estado,
            LocalDateTime fechaEntrega, boolean replanificable, EntidadBeneficiariaResponse entidadBeneficiaria,
            DonacionResponse donacion, Long idDonacionSegmentada) {
        this(id, direccion, pesoKg, volumenM3, estado, fechaEntrega, replanificable, entidadBeneficiaria, donacion,
                idDonacionSegmentada, java.util.List.of(), false, null);
    }
}
