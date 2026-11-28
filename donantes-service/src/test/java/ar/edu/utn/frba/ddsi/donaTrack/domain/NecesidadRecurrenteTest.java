package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class NecesidadRecurrenteTest {
    private final SubCategoria unaSubCategoria = new Categoria("General", false, false).agregarSubCategoria("Varios");
    private final LocalDate unaFecha = LocalDate.now();

    private final BienDonado unBienDonado = new BienDonado("", 5.0, "", unaFecha, Estado.NUEVO, UnidadMedida.KG, unaSubCategoria);

    @Test
    @DisplayName("TEST: Es posible reiniciar el periodo de la necesidad")
    public void reiniciarPeriodoDeLaNecesidad() {
        NecesidadRecurrente unaNecesidaRecurrente = new NecesidadRecurrente(unaSubCategoria, "Necesidad de prueba", 10.0, Frecuencia.SEMANAL);
        unaNecesidaRecurrente.registrarCantRecibida(unBienDonado);
        unaNecesidaRecurrente.reiniciarCiclo();

        Assertions.assertEquals(0, unaNecesidaRecurrente.getCantRecibida());
    }
}
