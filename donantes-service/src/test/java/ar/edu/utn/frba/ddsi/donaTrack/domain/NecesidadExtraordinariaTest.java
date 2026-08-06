package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class NecesidadExtraordinariaTest {
    private final SubCategoria unaSubCategoria = new Categoria("General", false, false).agregarSubCategoria("Varios");
    private final LocalDate unaFecha = LocalDate.now();

    private final BienDonado unBienDonado = new BienDonado("", 5.0, "", unaFecha, Estado.NUEVO, UnidadMedida.KG, unaSubCategoria);

    @Test
    @DisplayName("TEST: Es posible registrar una cantidad recibida de una donacion")
    public void registrarCantidadRecibidaDeUnaDonacion() {
        NecesidadExtraordinaria unaNecesidadExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 20.0);
        unaNecesidadExtraordinaria.registrarCantRecibida(unBienDonado);

        Assertions.assertEquals(5, unaNecesidadExtraordinaria.getCantRecibida());
    }

    @Test
    @DisplayName("TEST: Es posible ir registrando las cantidades recibidas de varias donaciones")
    public void registrarCantidadesRecibidasDeVariasDonaciones() {
        NecesidadExtraordinaria unaNecesidaExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 20.0);
        unaNecesidaExtraordinaria.registrarCantRecibida(unBienDonado);
        unaNecesidaExtraordinaria.registrarCantRecibida(unBienDonado);

        Assertions.assertEquals(10, unaNecesidaExtraordinaria.getCantRecibida());
    }

    @Test
    @DisplayName("TEST: Una necesidad no esta satisfecha si no se alcanza por lo menos la cantidad requerida")
    public void necesidadNoSatisfecha() {
        NecesidadExtraordinaria unaNecesidaExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 20.0);
        unaNecesidaExtraordinaria.registrarCantRecibida(unBienDonado);

        Assertions.assertFalse(unaNecesidaExtraordinaria.estaSatisfecha());
    }

    @Test
    @DisplayName("TEST: Una necesidad esta satisfecha si se alcanza al menos la cantida requerida")
    public void necesidadSatisfecha() {
        NecesidadExtraordinaria unaNecesidaExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 5.0);
        unaNecesidaExtraordinaria.registrarCantRecibida(unBienDonado);

        Assertions.assertTrue(unaNecesidaExtraordinaria.estaSatisfecha());
    }

    @Test
    @DisplayName("TEST: Una necesidad esta satisfecha si se supera la cantidad requerida")
    public void necesidadSuperaySatisfecha() {
        NecesidadExtraordinaria unaNecesidaExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 2.0);
        unaNecesidaExtraordinaria.registrarCantRecibida(unBienDonado);

        Assertions.assertTrue(unaNecesidaExtraordinaria.estaSatisfecha());
    }
}
