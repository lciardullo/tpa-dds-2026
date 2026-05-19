package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AlgoritmoPrioridadSubAtendidos implements AlgoritmoDeAsignacion{
    @Override
    public List<ResultadoAsignacion> obtenerCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
        List<ResultadoAsignacion> resultados = new ArrayList<>();
        LocalDate haceTresMeses = LocalDate.now().minusMonths(3);

        for (EntidadBeneficiaria entidad : entidades) {

           // long donacionesRecibidas = DonacionRepository.findByEntidadAndFechaAfter(entidad, haceTresMeses).size();
            //ver como resolver esto
            long donacionesRecibidas= 1;

            BigDecimal puntuacion = BigDecimal.valueOf(Math.max(0, 100 - donacionesRecibidas * 5));

            resultados.add(new ResultadoAsignacion(entidad,puntuacion));
        }

        return resultados.stream()
                .sorted((a, b) -> b.getPuntuacion().compareTo(a.getPuntuacion()))
                .limit(10)
                .collect(Collectors.toList());
    }
}
