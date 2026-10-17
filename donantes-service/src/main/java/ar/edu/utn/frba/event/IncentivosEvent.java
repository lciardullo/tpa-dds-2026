package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record IncentivosEvent(UUID eventoId, long versionPerfil, String tipo,
        UUID donanteId, String nombre, String tipoDonante, MedioContacto medioPreferido,
        Long donacionId, Long organizacionId, String categoriaDonacion, Integer cantidadBienes,
        BigDecimal valorEstimado, String estado, LocalDateTime fechaDonacion) {
}
