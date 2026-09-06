package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record DonacionProcesadaRequest(
        Long donacionId,
        UUID donanteId,
        Long organizacionId,
        String categoriaDonacion,
        int cantidadBienes,
        BigDecimal valorEstimado,
        String estado,
        LocalDateTime fechaDonacion
) {
}
