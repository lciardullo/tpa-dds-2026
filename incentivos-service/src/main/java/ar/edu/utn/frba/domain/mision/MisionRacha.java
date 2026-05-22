package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;

import java.time.LocalDate;

public class MisionRacha extends Mision {

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {

        if (progreso.getUltimaActualizacion() == null) {

            progreso.incrementar();

            if (fueCumplida(progreso)) {
                progreso.completar();
            }

            return;
        }

        LocalDate ultima =
                progreso.getUltimaActualizacion().toLocalDate();

        LocalDate actual =
                donacion.getFechaDonacion().toLocalDate();

        if (ultima.plusMonths(1).getMonth() == actual.getMonth()
                || ultima.getMonth() == actual.getMonth()) {

            progreso.incrementar();

            if (fueCumplida(progreso)) {
                progreso.completar();
            }

        } else {

            progreso.resetear();
            progreso.incrementar();
        }
    }
}