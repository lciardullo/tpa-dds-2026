package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.mision.MisionRacha;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import org.junit.jupiter.api.Test;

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
}