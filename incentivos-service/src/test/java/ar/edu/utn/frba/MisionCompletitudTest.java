package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.mision.MisionCompletitud;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MisionCompletitudTest {

    @Test
    public void actualizarProgresoCuentaCategoriasDistintasPorProgreso() {
        MisionCompletitud mision = new MisionCompletitud();

        ProgresoMision progresoA = new ProgresoMision();
        ProgresoMision progresoB = new ProgresoMision();

        DonacionProcesada donacionRopa = new DonacionProcesada();
        donacionRopa.setCategoriaDonacion("ROPA");

        DonacionProcesada donacionAlimentos = new DonacionProcesada();
        donacionAlimentos.setCategoriaDonacion("ALIMENTOS");

        mision.actualizarProgreso(progresoA, donacionRopa);
        mision.actualizarProgreso(progresoA, donacionAlimentos);
        mision.actualizarProgreso(progresoB, donacionRopa);

        assertEquals(2, progresoA.getValorActual());
        assertEquals(1, progresoB.getValorActual());
    }
}
