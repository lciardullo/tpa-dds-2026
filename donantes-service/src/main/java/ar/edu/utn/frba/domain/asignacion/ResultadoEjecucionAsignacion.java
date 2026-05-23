package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class ResultadoEjecucionAsignacion {
    private final TipoAlgoritmoAsignacion algoritmoSolicitado;
    private final Map<TipoAlgoritmoAsignacion, List<EntidadBeneficiaria>> candidatosPorAlgoritmo;
    private final List<EntidadBeneficiaria> coincidencias;
    private final List<EntidadBeneficiaria> candidatosParaSeleccionFinal;

    public ResultadoEjecucionAsignacion(
            TipoAlgoritmoAsignacion algoritmoSolicitado,
            Map<TipoAlgoritmoAsignacion, List<EntidadBeneficiaria>> candidatosPorAlgoritmo,
            List<EntidadBeneficiaria> coincidencias,
            List<EntidadBeneficiaria> candidatosParaSeleccionFinal
    ) {
        this.algoritmoSolicitado = algoritmoSolicitado;
        this.candidatosPorAlgoritmo = candidatosPorAlgoritmo;
        this.coincidencias = coincidencias;
        this.candidatosParaSeleccionFinal = candidatosParaSeleccionFinal;
    }
}
