package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class AlgoritmoCompatibilidadSemantica implements AlgoritmoDeAsignacion{

    @Override
    public TipoAlgoritmoAsignacion getTipo() {
        return TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA;
    }

    @Override
    public List<ResultadoAsignacion> obtenerCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
        SubCategoria subCategoriabien = donacion.getSubCategoria();

        List<ResultadoAsignacion> resultados = new ArrayList<>();

        for (EntidadBeneficiaria entidad : entidades) {
            List<Necesidad> necesidades = new ArrayList<>();
            necesidades.addAll(entidad.getNecesidadesRecurrentes());
            necesidades.addAll(entidad.getNecesidadesExtraordinarias());

            necesidades.removeIf(Necesidad::estaSatisfecha);
            long necesidadesCoincidentes = necesidades.stream()
                    .filter(necesidad -> Objects.equals(
                            necesidad.getSubCategoria().getId(),
                            subCategoriabien.getId()
                    ))
                    .count();

            long totalNecesidades = necesidades.size();


            BigDecimal puntuacion;
            if (totalNecesidades > 0) {
                puntuacion = BigDecimal.valueOf(
                        (necesidadesCoincidentes * 100.0) / totalNecesidades
                );
            } else {
                puntuacion = BigDecimal.ZERO;
            }


            if (puntuacion.compareTo(BigDecimal.ZERO) > 0) {
                resultados.add(new ResultadoAsignacion (entidad,puntuacion));
            }
        }

        return resultados.stream()
                .sorted((a, b) -> b.getPuntuacion().compareTo(a.getPuntuacion()))
                .limit(10)
                .collect(Collectors.toList());
    }
}
