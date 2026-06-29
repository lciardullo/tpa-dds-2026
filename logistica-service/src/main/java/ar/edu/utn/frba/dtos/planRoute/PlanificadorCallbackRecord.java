package ar.edu.utn.frba.integration.planificador.dto;

import java.time.LocalDateTime;

public record PlanificadorCallbackRecord(
        Long id,
        LocalDateTime fechaRecepcion,
        PlanningResultDto resultado
) {
}
