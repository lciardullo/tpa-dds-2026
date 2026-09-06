package ar.edu.utn.frba.service.metrica;

import ar.edu.utn.frba.dto.response.MetricasResponse;
import java.util.UUID;

public interface MetricaService {

    MetricasResponse
    findMetricasByDonanteId(UUID donanteId);

}
