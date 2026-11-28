package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RankingAsignacionDTO(String algoritmoSolicitado, List<CandidatoDTO> compatibilidadSemantica,
        List<CandidatoDTO> prioridadSubAtendidos, List<CandidatoDTO> coincidencias,
        List<CandidatoDTO> candidatosParaSeleccionFinal) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CandidatoDTO(EntidadBeneficiariaDTO entidad, BigDecimal puntuacion, List<NecesidadCandidataDTO> necesidades) {
    }
    public record NecesidadCandidataDTO(Long id, String descripcion, double pendiente) {}
}
