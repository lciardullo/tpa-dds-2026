package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.DonacionesMensualesResponse;
import java.util.List;

import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.service.metrica.MetricaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/metricas")
public class MetricaController {

    private final MetricaService metricaService;

    public MetricaController(
            MetricaService metricaService
    ) {
        this.metricaService = metricaService;
    }

    @GetMapping("/{donanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public MetricasResponse
    getMetricasByDonanteId(
            @PathVariable UUID donanteId
    ) {

        return metricaService
                .findMetricasByDonanteId(donanteId);
    }

    @GetMapping("/{donanteId}/historial")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<DonacionesMensualesResponse> historial(@PathVariable UUID donanteId) {
        return metricaService.historial(donanteId);
    }
}
