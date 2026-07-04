package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DonacionProcesadaRequest(
        Long donacionId,
        Long donanteId,
        Long organizacionId,
        String categoriaDonacion,
        int cantidadBienes,
        BigDecimal valorEstimado,
        String estado,
        LocalDateTime fechaDonacion
) {
}
