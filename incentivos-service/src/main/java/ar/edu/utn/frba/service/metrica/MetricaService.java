package ar.edu.utn.frba.service.metrica;

import ar.edu.utn.frba.dto.response.DonacionesMensualesResponse;
import java.util.List;

import ar.edu.utn.frba.dto.response.MetricasResponse;
import java.util.UUID;

public interface MetricaService {

    MetricasResponse
    findMetricasByDonanteId(UUID donanteId);

    List<DonacionesMensualesResponse> historial(UUID donanteId);

}
