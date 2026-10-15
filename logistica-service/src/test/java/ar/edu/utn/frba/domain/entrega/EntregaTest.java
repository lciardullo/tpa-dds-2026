package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntregaTest {

    @Test
    void deberiaMarcarEntregaComoNoRecibida() {
        Entrega entrega = new Entrega(
                1L,
                "10",
                "20",
                new Direccion("Calle", "123", "Ciudad", "Provincia", 0d, 0d),
                10d,
                1d,
                EstadoEntrega.EN_RUTA,
                null,
                null,
                false
        );

        entrega.setIdDonacionSegmentada("99");
        entrega.marcarComoNoRecibida("La entidad no recibio la donacion");

        assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstado());
        assertEquals("La entidad no recibio la donacion", entrega.getMotivoFallida());
        assertNull(entrega.getFechaEntrega());
        assertFalse(entrega.isReplanificable());
        assertEquals("Entrega Fallida", entrega.getEstadosPendientes().getFirst().getEstado());
    }

    @Test
    void deberiaVolverAPendienteUnaEntregaNoRecibida() {
        Entrega entrega = new Entrega(
                1L,
                "10",
                "20",
                new Direccion("Calle", "123", "Ciudad", "Provincia", 0d, 0d),
                10d,
                1d,
                EstadoEntrega.REPLANIFICABLE,
                null,
                "Incidente logistico",
                true
        );

        entrega.volverAPendiente();

        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertNull(entrega.getMotivoFallida());
        assertNull(entrega.getFechaEntrega());
        assertFalse(entrega.isReplanificable());
    }
}
