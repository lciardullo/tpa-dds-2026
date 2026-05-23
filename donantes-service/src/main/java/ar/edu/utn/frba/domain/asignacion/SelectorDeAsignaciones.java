package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public class SelectorDeAsignaciones {
    List<AlgoritmoDeAsignacion> algoritmosDeAsignacion;

    SelectorDeAsignaciones (List<AlgoritmoDeAsignacion> algoritmos){
        this.algoritmosDeAsignacion= algoritmos;
    }

    public List<EntidadBeneficiaria> buscarCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> todasLasEntidades) {
        List<EntidadBeneficiaria> candidatosEnComun = null;
        List<EntidadBeneficiaria> todosLosCandidatos = new ArrayList<>();

        for (AlgoritmoDeAsignacion algoritmo : this.getAlgoritmosDeAsignacion()){
            List<ResultadoAsignacion> candidatosDelAlgoritmo = algoritmo.obtenerCandidatos(donacion, todasLasEntidades);
            List<EntidadBeneficiaria> entidadesSugeridas = candidatosDelAlgoritmo.stream()
                .map(ResultadoAsignacion::getEntidad)
                .collect(Collectors.toList());

            if (candidatosEnComun == null) {
                candidatosEnComun = new ArrayList<>(entidadesSugeridas);
            } else {
                candidatosEnComun.retainAll(entidadesSugeridas);  // Intersección correcta
            }

            todosLosCandidatos.addAll(entidadesSugeridas);
        }

        if (!candidatosEnComun.isEmpty()) {
            return candidatosEnComun;
        } else {
            return todosLosCandidatos;
        }
    }

}

