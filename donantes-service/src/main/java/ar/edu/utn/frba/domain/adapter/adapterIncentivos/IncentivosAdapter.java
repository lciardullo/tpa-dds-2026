package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface IncentivosAdapter {

    void sincronizarDonante(Long donanteId, String nombre, String tipoDonante, MedioContacto medioPreferido);

    void procesarDonacion(Long donacionId,
                          Long donanteId,
                          Long organizacionId,
                          String categoriaDonacion,
                          int cantidadBienes,
                          BigDecimal valorEstimado,
                          String estado,
                          LocalDateTime fechaDonacion);
}
