package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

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

        Map<TipoAlgoritmoAsignacion, List<ResultadoAsignacion>> candidatosPorAlgoritmo =
                new EnumMap<>(TipoAlgoritmoAsignacion.class);

        for (AlgoritmoDeAsignacion algoritmo : algoritmosAEjecutar) {
            List<ResultadoAsignacion> resultadosAlgoritmo = algoritmo.obtenerCandidatos(donacion, todasLasEntidades);
            candidatosPorAlgoritmo.put(algoritmo.getTipo(), deDuplicar(resultadosAlgoritmo));
        }

        List<ResultadoAsignacion> coincidencias = obtenerCoincidencias(candidatosPorAlgoritmo);
        List<ResultadoAsignacion> candidatosParaSeleccionFinal =
                !coincidencias.isEmpty() ? coincidencias : unirCandidatos(candidatosPorAlgoritmo);

        return new ResultadoEjecucionAsignacion(
                algoritmoSolicitado,
                candidatosPorAlgoritmo,
                coincidencias,
                candidatosParaSeleccionFinal
        );
    }

    public List<ResultadoAsignacion> buscarCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> todasLasEntidades) {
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

    private List<ResultadoAsignacion> obtenerCoincidencias(
            Map<TipoAlgoritmoAsignacion, List<ResultadoAsignacion>> candidatosPorAlgoritmo
    ) {
        if (candidatosPorAlgoritmo.size() < 2) {
            return List.of();
        }

        List<Long> candidatoCoincidentes = null;
        for (List<ResultadoAsignacion> candidatos : candidatosPorAlgoritmo.values()) {
            List<Long> idsAlgoritmo = candidatos.stream().map(r -> r.getEntidad().getId()).toList();
            if (candidatoCoincidentes == null) {
                candidatoCoincidentes = new ArrayList<>(idsAlgoritmo);
            } else {
                candidatoCoincidentes.retainAll(idsAlgoritmo);
            }
        }

        if (candidatoCoincidentes == null || candidatoCoincidentes.isEmpty()) {
            return List.of();
        }


        List<ResultadoAsignacion> aparicionesCoincidentes = new ArrayList<>();
        for (List<ResultadoAsignacion> candidatos : candidatosPorAlgoritmo.values()) {
            for (ResultadoAsignacion resultado : candidatos) {
                if (candidatoCoincidentes.contains(resultado.getEntidad().getId())) {
                    aparicionesCoincidentes.add(resultado);
                }
            }
        }

        return deDuplicar(aparicionesCoincidentes);
    }

    private List<ResultadoAsignacion> unirCandidatos(
            Map<TipoAlgoritmoAsignacion, List<ResultadoAsignacion>> candidatosPorAlgoritmo
    ) {
        List<ResultadoAsignacion> todosLosCandidatos = new ArrayList<>();
        candidatosPorAlgoritmo.values().forEach(todosLosCandidatos::addAll);
        return deDuplicar(todosLosCandidatos);
    }

    private List<ResultadoAsignacion> deDuplicar(List<ResultadoAsignacion> resultados) {
        Map<Long, ResultadoAsignacion> mapeoUnico = new LinkedHashMap<>();

        for (ResultadoAsignacion resultado : resultados) {
            Long entidadId = resultado.getEntidad().getId();

            if (mapeoUnico.containsKey(entidadId)) {
                ResultadoAsignacion existente = mapeoUnico.get(entidadId);
                BigDecimal nuevaPuntuacion = existente.getPuntuacion().add(resultado.getPuntuacion());
                mapeoUnico.put(entidadId, new ResultadoAsignacion(existente.getEntidad(), nuevaPuntuacion));
            } else {
                mapeoUnico.put(entidadId, resultado);
            }
        }

        return mapeoUnico.values().stream()
                .sorted((r1, r2) -> r2.getPuntuacion().compareTo(r1.getPuntuacion()))
                .toList();
    }
}
