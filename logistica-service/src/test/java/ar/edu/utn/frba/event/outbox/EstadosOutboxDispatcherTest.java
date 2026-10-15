package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.event.EstadoDonacionPublisher;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.mockito.Mockito.*;

class EstadosOutboxDispatcherTest {
    @Test void unBrokerCaidoConservaElEventoYSeReintentaSinConfirmarlo() {
        var store = mock(EstadosOutboxStore.class);
        var publisher = mock(EstadoDonacionPublisher.class);
        var evento = new EstadoDonacionEvent(UUID.randomUUID().toString(), 101L, 1L, "En Traslado", Instant.now());
        var pendiente = new EstadosOutboxStore.Pendiente(1L, "lease", 0, evento);
        when(store.tomar()).thenReturn(pendiente).thenReturn(null);
        doThrow(new IllegalStateException("Broker caído")).when(publisher).publicar(evento);
        new EstadosOutboxDispatcher(store, publisher).despachar();
        verify(store).reintentar(pendiente, "Broker caído");
        verify(store, never()).confirmar(any());
    }
    @Test void soloRetiraElEventoDespuesDeLaConfirmacionDelBroker() {
        var store = mock(EstadosOutboxStore.class);
        var publisher = mock(EstadoDonacionPublisher.class);
        var evento = new EstadoDonacionEvent(UUID.randomUUID().toString(), 101L, 1L, "En Traslado", Instant.now());
        var pendiente = new EstadosOutboxStore.Pendiente(1L, "lease", 0, evento);
        when(store.tomar()).thenReturn(pendiente).thenReturn(null);
        new EstadosOutboxDispatcher(store, publisher).despachar();
        var orden = inOrder(publisher, store);
        orden.verify(publisher).publicar(evento); orden.verify(store).confirmar(pendiente);
    }
}
