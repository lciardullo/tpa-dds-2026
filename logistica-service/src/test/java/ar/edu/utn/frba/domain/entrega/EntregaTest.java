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

        assertEquals(EstadoEntrega.EN_REVISION, entrega.getEstado());
        assertEquals("La entidad no recibio la donacion", entrega.getMotivoFallida());
        assertNull(entrega.getFechaEntrega());
        assertFalse(entrega.isReplanificable());
        assertEquals("En Revisión", entrega.getEstadosPendientes().getFirst().getEstado());
    }

    @Test void conservaLaDeclaracionDelChoferYElReclamoAlResolver() {
        for (var destino : java.util.List.of(EstadoEntrega.EN_DEPOSITO, EstadoEntrega.REPLANIFICABLE, EstadoEntrega.ENTREGADA)) {
            var entrega = new Entrega(1L, "10", "20", "99", null, 1, 1, EstadoEntrega.ENTREGADA,
                    java.time.LocalDateTime.of(2026, 10, 16, 10, 0), null, false);
            entrega.setFotos(new java.util.ArrayList<>(java.util.List.of("/imagenes/prueba.jpg")));
            var fecha = entrega.getFechaEntrega();
            entrega.marcarComoNoRecibida("No llegó");
            assertEquals(fecha, entrega.getFechaEntrega());
            assertEquals("ENTREGADA", entrega.getRevisiones().getFirst().getEstadoAnterior());
            org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                    () -> entrega.resolverRevision(destino, " "));
            entrega.resolverRevision(destino, "Se verificó el caso");
            assertEquals(destino, entrega.getEstado());
            assertEquals("No llegó", entrega.getRevisiones().getFirst().getMotivo());
            assertEquals(fecha, entrega.getRevisiones().getFirst().getFechaEntregaChofer());
            assertEquals(java.util.List.of("/imagenes/prueba.jpg"), entrega.getRevisiones().getFirst().getFotos());
            assertEquals("Se verificó el caso", entrega.getRevisiones().getFirst().getMotivoResolucion());
            assertEquals(destino == EstadoEntrega.ENTREGADA, entrega.isRecepcionConfirmada());
            assertEquals(destino == EstadoEntrega.REPLANIFICABLE, entrega.isReplanificable());
            org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                    () -> entrega.resolverRevision(destino, "Otra resolución"));
        }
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
