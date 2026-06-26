package ar.edu.utn.frba.dtos.planRoute;

import java.time.LocalDateTime;

public record PlanificadorCallbackRecord(
        Long id,
        LocalDateTime fechaRecepcion,
        PlanningResultDto resultado
) {
}
