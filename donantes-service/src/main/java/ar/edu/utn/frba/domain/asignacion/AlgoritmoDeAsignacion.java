package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;

import java.util.List;

public interface AlgoritmoDeAsignacion {
        List<ResultadoAsignacion> obtenerCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades);
}
