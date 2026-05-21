package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AlgoritmoCompatibilidadSemantica implements AlgoritmoDeAsignacion{

    @Override
    public List<ResultadoAsignacion> obtenerCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
        SubCategoria subCategoriabien = donacion.getBienDonado().getSubCategoria();

        List<ResultadoAsignacion> resultados = new ArrayList<>();

        for (EntidadBeneficiaria entidad : entidades) {
            List<Necesidad> necesidades = new ArrayList<>();
            necesidades.addAll(entidad.getNecesidadesRecurrentes());
            necesidades.addAll(entidad.getNecesidadesExtraordinarias());

            long necesidadesCoincidentes = necesidades.stream()
                    .filter(necesidad -> necesidad.getSubCategoria().equals(subCategoriabien))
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
