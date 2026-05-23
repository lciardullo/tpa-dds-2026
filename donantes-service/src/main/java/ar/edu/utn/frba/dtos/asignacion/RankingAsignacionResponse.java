package ar.edu.utn.frba.dtos.asignacion;

import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;

import java.util.List;

public record RankingAsignacionResponse(
        TipoAlgoritmoAsignacion algoritmoSolicitado,
        List<EntidadBeneficiariaResponse> candidatosCompatibilidadSemantica,
        List<EntidadBeneficiariaResponse> candidatosPrioridadSubAtendidos,
        List<EntidadBeneficiariaResponse> coincidencias,
        List<EntidadBeneficiariaResponse> candidatosParaSeleccionFinal
) {
}
