package ar.edu.utn.frba.service.metrica;

import ar.edu.utn.frba.dto.response.MetricasResponse;

public interface MetricaService {

    MetricasResponse
    findMetricasByDonanteId(Long donanteId);

}