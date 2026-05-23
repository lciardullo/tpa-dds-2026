package ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;

import java.util.List;

public interface AsignacionDeDonacionesService {
     List<EntidadBeneficiaria> obtenerRankingDeAsignacion(DonacionSegmentada donacion);

     void obtenerCandidatosNocturno();
}

