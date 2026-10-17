package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@DiscriminatorValue("RACHA")
public class MisionRacha extends Mision {

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {
        LocalDateTime fechaDonacion = donacion.getFechaDonacion() != null
                ? donacion.getFechaDonacion()
                : LocalDateTime.now();
        YearMonth periodoActual = YearMonth.from(fechaDonacion);

        if (progreso.getUltimaActualizacion() == null) {

            progreso.incrementar(fechaDonacion);

            if (fueCumplida(progreso)) {
                progreso.completar(fechaDonacion);
            }

            return;
        }

        YearMonth ultimoPeriodo =
                YearMonth.from(progreso.getUltimaActualizacion());

        if (!periodoActual.isAfter(ultimoPeriodo)) return;

        if (ultimoPeriodo.equals(periodoActual.minusMonths(1))) {

            progreso.incrementar(fechaDonacion);

            if (fueCumplida(progreso)) {
                progreso.completar(fechaDonacion);
            }

        } else {

            progreso.resetear();
            progreso.incrementar(fechaDonacion);
        }
    }
}
