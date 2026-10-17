package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ar.edu.utn.frba.exceptions.BusinessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @ParameterizedTest
    @EnumSource(value = EstadoEntrega.class, names = {"EN_DEPOSITO", "REPLANIFICABLE", "ENTREGADA"})
    void conservaLaDeclaracionDelChoferYElReclamoAlResolver(EstadoEntrega destino) {
        var entrega = new Entrega(1L, "10", "20", "99", null, 1, 1, EstadoEntrega.ENTREGADA,
                java.time.LocalDateTime.of(2026, 10, 16, 10, 0), null, false);
        entrega.setFotos(new java.util.ArrayList<>(java.util.List.of("/imagenes/prueba.jpg")));
        var fecha = entrega.getFechaEntrega();
        entrega.marcarComoNoRecibida("No llegó");
        assertEquals(fecha, entrega.getFechaEntrega());
        assertEquals("ENTREGADA", entrega.getRevisiones().getFirst().getEstadoAnterior());
        assertThrows(BusinessException.class,
                () -> entrega.resolverRevision(destino, " "));
        entrega.resolverRevision(destino, "Se verificó el caso");
        assertEquals(destino, entrega.getEstado());
        assertEquals("No llegó", entrega.getRevisiones().getFirst().getMotivo());
        assertEquals(fecha, entrega.getRevisiones().getFirst().getFechaEntregaChofer());
        assertEquals(java.util.List.of("/imagenes/prueba.jpg"), entrega.getRevisiones().getFirst().getFotos());
        assertEquals("Se verificó el caso", entrega.getRevisiones().getFirst().getMotivoResolucion());
        assertEquals(destino == EstadoEntrega.ENTREGADA, entrega.isRecepcionConfirmada());
        assertEquals(destino == EstadoEntrega.REPLANIFICABLE, entrega.isReplanificable());
        assertThrows(BusinessException.class,
                () -> entrega.resolverRevision(destino, "Otra resolución"));
    }

    @ParameterizedTest
    @EnumSource(value = EstadoEntrega.class, names = {"EN_RUTA", "ENTREGADA"}, mode = EnumSource.Mode.EXCLUDE)
    void noPermiteReclamarUnaEntregaFueraDelRecorridoDeRecepcion(EstadoEntrega estado) {
        var entrega = entregaEn(estado);

        assertThrows(BusinessException.class, () -> entrega.marcarComoNoRecibida("No llegó"));

        assertEquals(estado, entrega.getEstado());
        assertTrue(entrega.getRevisiones().isEmpty());
        assertTrue(entrega.getEstadosPendientes().isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void reclamoSinMotivoNoModificaLaEntrega(String motivo) {
        var entrega = entregaEn(EstadoEntrega.ENTREGADA);

        assertThrows(BusinessException.class, () -> entrega.marcarComoNoRecibida(motivo));

        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
        assertTrue(entrega.getRevisiones().isEmpty());
        assertTrue(entrega.getEstadosPendientes().isEmpty());
    }

    @Test
    void unaRecepcionConfirmadaNoPuedeVolverAReclamarse() {
        var entrega = entregaEn(EstadoEntrega.ENTREGADA);
        entrega.confirmarRecepcion();

        assertThrows(BusinessException.class, () -> entrega.marcarComoNoRecibida("No llegó"));

        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
        assertTrue(entrega.isRecepcionConfirmada());
        assertTrue(entrega.getRevisiones().isEmpty());
        assertTrue(entrega.getEstadosPendientes().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoEntrega.class, names = {"EN_DEPOSITO", "REPLANIFICABLE", "ENTREGADA"},
            mode = EnumSource.Mode.EXCLUDE)
    void resolverConUnDestinoInvalidoConservaElReclamoPendiente(EstadoEntrega destino) {
        var entrega = entregaEn(EstadoEntrega.EN_RUTA);
        entrega.marcarComoNoRecibida("No llegó");

        assertThrows(BusinessException.class, () -> entrega.resolverRevision(destino, "Verificado"));

        assertEquals(EstadoEntrega.EN_REVISION, entrega.getEstado());
        assertEquals(1, entrega.getRevisiones().size());
        assertNull(entrega.getRevisiones().getFirst().getResolucion());
        assertEquals(1, entrega.getEstadosPendientes().size());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoEntrega.class, names = {"NO_RECIBIDA", "REPLANIFICABLE"}, mode = EnumSource.Mode.EXCLUDE)
    void volverAPendienteNoReabreEntregasDeOtrosEstados(EstadoEntrega estado) {
        var entrega = entregaEn(estado);

        assertThrows(BusinessException.class, entrega::volverAPendiente);

        assertEquals(estado, entrega.getEstado());
        assertTrue(entrega.getEstadosPendientes().isEmpty());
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

    private Entrega entregaEn(EstadoEntrega estado) {
        return new Entrega(1L, "10", "20", "99", null, 10d, 1d, estado, null, null, false);
    }
}
