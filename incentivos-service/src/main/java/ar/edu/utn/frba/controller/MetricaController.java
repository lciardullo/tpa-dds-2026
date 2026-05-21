package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.service.metrica.MetricaService;

public class MetricaController {

    private final MetricaService metricaService;

    public MetricaController(
            MetricaService metricaService
    ) {
        this.metricaService = metricaService;
    }

    public MetricasResponse
    getMetricasByDonanteId(Long donanteId) {

        return metricaService
                .findMetricasByDonanteId(donanteId);
    }
}