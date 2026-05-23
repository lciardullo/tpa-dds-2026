package ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces;

import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;

public interface AsignacionDeDonacionesService {
     RankingAsignacionResponse obtenerRankingDeAsignacion(Long donacionSegmentadaId, TipoAlgoritmoAsignacion algoritmo);

     void obtenerCandidatosNocturno();
}
