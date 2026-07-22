package ar.edu.utn.frba.dtos.asignacion;

import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;

import java.util.List;

public record RankingAsignacionResponse(
        TipoAlgoritmoAsignacion algoritmoSolicitado,
        List<CandidatoResponse> compatibilidadSemantica,
        List<CandidatoResponse> prioridadSubAtendidos,
        List<CandidatoResponse> coincidencias,
        List<CandidatoResponse> candidatosParaSeleccionFinal
) {}
