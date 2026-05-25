package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DonanteTest {

    @Test
    public void actualizarAnaliticaAumentaImpactoAcumulado() {

        Donante perfil =
                new Donante();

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

    @Test
    public void actualizarAnaliticaGuardaDonacionYCuentaOrganizacionesUnicas() {
        Donante perfil = new Donante();

        DonacionProcesada donacion1 = new DonacionProcesada();
        donacion1.setOrganizacionId(10L);
        donacion1.setValorEstimado(BigDecimal.valueOf(100));

        DonacionProcesada donacion2 = new DonacionProcesada();
        donacion2.setOrganizacionId(10L);
        donacion2.setValorEstimado(BigDecimal.valueOf(200));

        DonacionProcesada donacion3 = new DonacionProcesada();
        donacion3.setOrganizacionId(11L);
        donacion3.setValorEstimado(BigDecimal.valueOf(300));

        perfil.actualizarAnalitica(donacion1);
        perfil.actualizarAnalitica(donacion2);
        perfil.actualizarAnalitica(donacion3);

        assertEquals(3, perfil.getDonaciones().size());
        assertEquals(3, perfil.getTotalDonacionesHistoricas());
        assertEquals(2, perfil.getTotalOrganizacionesAyudadas());
        Assertions.assertEquals(BigDecimal.valueOf(600), perfil.getImpactoAcumulado());
    }
}
