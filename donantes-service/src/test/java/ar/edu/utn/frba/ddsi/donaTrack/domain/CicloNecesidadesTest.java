package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CicloNecesidadesTest {
    private Necesidad necesidad(Frecuencia frecuencia) {
        var sub = new Categoria("Alimentos", false, false).agregarSubCategoria("Fideos");
        return new Necesidad(frecuencia == null ? TipoNecesidad.EXTRAORDINARIA : TipoNecesidad.RECURRENTE,
                sub, "Fideos para el comedor", 100.0, frecuencia);
    }

    @ParameterizedTest
    @EnumSource(Frecuencia.class)
    void renuevaPeriodosSinArrastrarRecepcionesNiCorreccionesAtrasadas(Frecuencia frecuencia) {
        var n = necesidad(frecuencia);
        var hoy = Necesidad.hoy();
        var anterior = hoy.minusYears(2);
        n.setInicioPeriodo(n.periodoDe(anterior));
        n.setCantRecibida(100.0);
        assertEquals(100.0, n.getCantPendiente()); // También antes del próximo disparo del scheduler.
        n.renovarPeriodo(hoy);
        n.ajustarRecepcion(100, anterior, hoy);
        assertEquals(0.0, n.getCantRecibida());
        n.ajustarRecepcion(25, hoy, hoy);
        n.ajustarRecepcion(-100, anterior, hoy);
        n.renovarPeriodo(hoy);
        assertEquals(25.0, n.getCantRecibida());
        assertEquals(75.0, n.getCantPendiente());
        assertTrue(n.getProximaRenovacion().isAfter(hoy));
    }

    @Test
    void extraordinariaCubiertaPermaneceSatisfechaSinRenovarYAdmiteExcedente() {
        var n = necesidad(null);
        n.ajustarRecepcion(110, Necesidad.hoy(), Necesidad.hoy());
        n.renovarPeriodo(Necesidad.hoy().plusYears(2));
        assertTrue(n.estaSatisfecha());
        assertEquals(110, n.getCantRecibida());
        assertEquals(0, n.getCantPendiente());
        assertEquals(100, n.getPorcentajeCubierto());
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1, 0, Double.NaN, Double.POSITIVE_INFINITY})
    void rechazaCantidadesInvalidasEnAltaYEdicion(double cantidad) {
        var n = necesidad(null);
        assertThrows(IllegalArgumentException.class, () -> new Necesidad(TipoNecesidad.EXTRAORDINARIA,
                n.getSubCategoria(), "Pedido", cantidad, null));
        assertThrows(IllegalArgumentException.class, () -> n.actualizarDatos(n.getSubCategoria(), "Pedido", cantidad, null));
        assertThrows(IllegalArgumentException.class, () -> n.actualizarDatos(n.getSubCategoria(), " ", 1.0, null));
    }
}
