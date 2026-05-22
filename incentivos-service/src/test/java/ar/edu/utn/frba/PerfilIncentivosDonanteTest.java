package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PerfilIncentivosDonanteTest {

    @Test
    public void actualizarAnaliticaAumentaImpactoAcumulado() {

        PerfilIncentivosDonante perfil =
                new PerfilIncentivosDonante();

        DonacionProcesada donacion =
                new DonacionProcesada();

        donacion.setValorEstimado(
                BigDecimal.valueOf(5000)
        );

        perfil.actualizarAnalitica(donacion);

        assertEquals(
                BigDecimal.valueOf(5000),
                perfil.getImpactoAcumulado()
        );
    }
}