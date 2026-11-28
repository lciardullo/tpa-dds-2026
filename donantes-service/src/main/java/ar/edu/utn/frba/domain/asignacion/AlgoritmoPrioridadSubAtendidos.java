package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AlgoritmoPrioridadSubAtendidos implements AlgoritmoDeAsignacion{
    @Override
    public TipoAlgoritmoAsignacion getTipo() {
        return TipoAlgoritmoAsignacion.PRIORIDAD_SUB_ATENDIDOS;
    }

    @Override
    public List<ResultadoAsignacion> obtenerCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
        List<ResultadoAsignacion> resultados = new ArrayList<>();

        for (EntidadBeneficiaria entidad : entidades) {
            if (entidad.getNecesidadesActivas().stream().noneMatch(n -> !n.estaSatisfecha()
                    && java.util.Objects.equals(n.getSubCategoria().getId(), donacion.getSubCategoria().getId()))) continue;
            long donacionesRecibidasEnElTrimestre = entidad.contarDonacionesDelUltimoTrimestre();


            BigDecimal puntuacion = BigDecimal.valueOf(Math.max(0, 100 - donacionesRecibidasEnElTrimestre * 5));

            resultados.add(new ResultadoAsignacion(entidad,puntuacion));
        }

        return resultados.stream()
                .sorted((a, b) -> b.getPuntuacion().compareTo(a.getPuntuacion()))
                .limit(10)
                .collect(Collectors.toList());
    }
}
