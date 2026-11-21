package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;
import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/asignaciones")
public class AsignacionDeDonacionesController {

    private final AsignacionDeDonacionesService asignacionDeDonacionesService;

    public AsignacionDeDonacionesController(AsignacionDeDonacionesService asignacionDeDonacionesService) {
        this.asignacionDeDonacionesService = asignacionDeDonacionesService;
    }

    @PostMapping("/donaciones-segmentadas/{donacionSegmentadaId}/ranking")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ASIGNAR_DONACIONES')")
    @FlowLog(event = "donation.matching.completed", value = "Candidatos de asignación calculados")
    public RankingAsignacionResponse ejecutarAlgoritmosADemanda(
            @PathVariable Long donacionSegmentadaId,
            @RequestParam(defaultValue = "TODOS") TipoAlgoritmoAsignacion algoritmo
    ) {
        return asignacionDeDonacionesService.obtenerRankingDeAsignacion(donacionSegmentadaId, algoritmo);
    }
}
