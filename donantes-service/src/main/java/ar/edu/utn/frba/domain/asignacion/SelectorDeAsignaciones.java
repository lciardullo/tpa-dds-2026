package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Getter
@Component
public class SelectorDeAsignaciones {
    List<AlgoritmoDeAsignacion> algoritmosDeAsignacion;

    public SelectorDeAsignaciones(List<AlgoritmoDeAsignacion> algoritmos) {
        this.algoritmosDeAsignacion = algoritmos;
    }

    public ResultadoEjecucionAsignacion ejecutarMatchmaking(
            TipoAlgoritmoAsignacion algoritmoSolicitado,
            DonacionSegmentada donacion,
            List<EntidadBeneficiaria> todasLasEntidades
    ) {
        List<AlgoritmoDeAsignacion> algoritmosAEjecutar = obtenerAlgoritmosAEjecutar(algoritmoSolicitado);
        Map<TipoAlgoritmoAsignacion, List<EntidadBeneficiaria>> candidatosPorAlgoritmo =
                new EnumMap<>(TipoAlgoritmoAsignacion.class);

        for (AlgoritmoDeAsignacion algoritmo : algoritmosAEjecutar) {
            List<EntidadBeneficiaria> entidadesSugeridas = algoritmo.obtenerCandidatos(donacion, todasLasEntidades)
                    .stream()
                    .map(ResultadoAsignacion::getEntidad)
                    .toList();
            candidatosPorAlgoritmo.put(algoritmo.getTipo(), deduplicar(entidadesSugeridas));
        }

        List<EntidadBeneficiaria> coincidencias = obtenerCoincidencias(candidatosPorAlgoritmo);
        List<EntidadBeneficiaria> candidatosParaSeleccionFinal =
                !coincidencias.isEmpty() ? coincidencias : unirCandidatos(candidatosPorAlgoritmo);

        return new ResultadoEjecucionAsignacion(
                algoritmoSolicitado,
                candidatosPorAlgoritmo,
                coincidencias,
                candidatosParaSeleccionFinal
        );
    }

    public List<EntidadBeneficiaria> buscarCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> todasLasEntidades) {
        return ejecutarMatchmaking(TipoAlgoritmoAsignacion.TODOS, donacion, todasLasEntidades)
                .getCandidatosParaSeleccionFinal();
    }

    private List<AlgoritmoDeAsignacion> obtenerAlgoritmosAEjecutar(TipoAlgoritmoAsignacion algoritmoSolicitado) {
        if (algoritmoSolicitado == TipoAlgoritmoAsignacion.TODOS) {
            return this.algoritmosDeAsignacion;
        }

        return this.algoritmosDeAsignacion.stream()
                .filter(algoritmo -> algoritmo.getTipo() == algoritmoSolicitado)
                .toList();
    }

    private List<EntidadBeneficiaria> obtenerCoincidencias(
            Map<TipoAlgoritmoAsignacion, List<EntidadBeneficiaria>> candidatosPorAlgoritmo
    ) {
        if (candidatosPorAlgoritmo.size() < 2) {
            return List.of();
        }

        List<EntidadBeneficiaria> coincidencias = null;
        for (List<EntidadBeneficiaria> candidatos : candidatosPorAlgoritmo.values()) {
            if (coincidencias == null) {
                coincidencias = new ArrayList<>(candidatos);
                continue;
            }

            List<Long> ids = candidatos.stream().map(EntidadBeneficiaria::getId).toList();
            coincidencias.removeIf(entidad -> !ids.contains(entidad.getId()));
        }

        return coincidencias == null ? List.of() : coincidencias;
    }

    private List<EntidadBeneficiaria> unirCandidatos(
            Map<TipoAlgoritmoAsignacion, List<EntidadBeneficiaria>> candidatosPorAlgoritmo
    ) {
        List<EntidadBeneficiaria> todosLosCandidatos = new ArrayList<>();
        candidatosPorAlgoritmo.values().forEach(todosLosCandidatos::addAll);
        return deduplicar(todosLosCandidatos);
    }

    private List<EntidadBeneficiaria> deduplicar(List<EntidadBeneficiaria> entidades) {
        return new ArrayList<>(new LinkedHashSet<>(entidades));
    }
}
