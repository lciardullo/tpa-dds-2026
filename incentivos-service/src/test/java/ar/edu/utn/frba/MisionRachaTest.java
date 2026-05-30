package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.mision.MisionRacha;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MisionRachaTest {

    @Test
    public void actualizarProgresoIncrementaValorActual() {

        MisionRacha mision =
                new MisionRacha();

        ProgresoMision progreso =
                new ProgresoMision();

        DonacionProcesada donacion =
                new DonacionProcesada();
        donacion.setFechaDonacion(
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );

        progreso.setValorActual(0);

        mision.actualizarProgreso(
                progreso,
                donacion
        );

        assertEquals(
                1,
                progreso.getValorActual()
        );
    }

    @Test
    public void actualizarProgresoMantieneRachaEntreDiciembreYEnero() {

        MisionRacha mision = new MisionRacha();
        mision.setObjetivo(3);

        ProgresoMision progreso = new ProgresoMision();
        progreso.setValorActual(1);
        progreso.setUltimaActualizacion(
                LocalDateTime.of(2025, 12, 15, 10, 0)
        );

        DonacionProcesada donacion = new DonacionProcesada();
        donacion.setFechaDonacion(
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );

        mision.actualizarProgreso(progreso, donacion);

        assertEquals(2, progreso.getValorActual());
    }
}
