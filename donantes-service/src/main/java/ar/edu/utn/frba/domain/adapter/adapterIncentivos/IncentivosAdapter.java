package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface IncentivosAdapter {

    void sincronizarDonante(UUID donanteId, String nombre, String tipoDonante, MedioContacto medioPreferido);

    void procesarDonacion(Long donacionId,
                          UUID donanteId,
                          Long organizacionId,
                          String categoriaDonacion,
                          int cantidadBienes,
                          BigDecimal valorEstimado,
                          String estado,
                          LocalDateTime fechaDonacion);
}
