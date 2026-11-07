package ar.edu.utn.frba.service.metrica.imp;

import ar.edu.utn.frba.dto.response.DonacionesMensualesResponse;
import java.util.List;
import java.util.HashMap;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.stream.IntStream;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.service.metrica.MetricaService;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class MetricaServiceImp
        implements MetricaService {

    private final DonanteJpaRepository repository;

    public MetricaServiceImp(
            DonanteJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public MetricasResponse
    findMetricasByDonanteId(UUID donanteId) {

        Donante perfil =
                repository.findByDonanteId(
                        donanteId
                ).orElse(null);

        if (perfil == null) {
            return null;
        }

        MetricasResponse response =
                new MetricasResponse();

        response.donanteId =
                perfil.getDonanteId();

        response.totalDonaciones =
                perfil.getTotalDonacionesHistoricas();

        response.totalMisionesCompletadas =
                perfil.getTotalMisionesCumplidas();

        response.totalOrganizacionesAyudadas =
                perfil.getTotalOrganizacionesAyudadas();

        response.categoriaActual =
                perfil.getCategoriaActual() != null ? perfil.getCategoriaActual().name() : null;

        response.impactoAcumulado =
                perfil.getImpactoAcumulado() != null ? perfil.getImpactoAcumulado().toString() : null;

        return response;
    }

    @Override
    public List<DonacionesMensualesResponse> historial(UUID donanteId) {
        var mes = YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        var inicio = mes.minusMonths(5);
        var cantidades = new HashMap<YearMonth, Long>();
        for (var fila : repository.historialMensual(donanteId, inicio.atDay(1).atStartOfDay(), mes.plusMonths(1).atDay(1).atStartOfDay()))
            cantidades.put(YearMonth.of(fila.anio(), fila.mes()), fila.cantidad());
        return IntStream.range(0, 6).mapToObj(i -> {
            var periodo = inicio.plusMonths(i);
            return new DonacionesMensualesResponse(periodo.getYear(), periodo.getMonthValue(),
                    cantidades.getOrDefault(periodo, 0L));
        }).toList();
    }
}
