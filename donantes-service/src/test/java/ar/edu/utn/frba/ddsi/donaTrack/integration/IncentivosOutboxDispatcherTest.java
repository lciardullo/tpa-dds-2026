package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.event.*;
import ar.edu.utn.frba.event.outbox.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class IncentivosOutboxDispatcherTest {
    final IncentivosOutboxRepository repository = mock(IncentivosOutboxRepository.class);
    final IncentivosPublisher publisher = mock(IncentivosPublisher.class);
    final ObjectMapper mapper = new ObjectMapper();
    final IncentivosOutboxDispatcher dispatcher = new IncentivosOutboxDispatcher(repository, publisher, mapper);

    @Test void caidaDelBrokerConservaEventoYReintentoUsaLaMismaIdentidad() {
        var entry = new IncentivosOutboxEntry("PERFIL");
        entry.setId(1L);
        var evento = new IncentivosEvent(entry.getEventoId(), 1, "PERFIL", UUID.randomUUID(),
                "Donante", "PERSONA_HUMANA", null, null, null, null, null, null, null, null);
        entry.setPayload(mapper.writeValueAsString(evento));
        when(repository.buscarParaEnviar(1L)).thenReturn(Optional.of(entry));
        doThrow(new IllegalStateException("Broker desconectado")).doNothing().when(publisher).publicarPerfil(any());
        dispatcher.despachar(1L);
        assertThat(entry.isEnviado()).isFalse();
        assertThat(entry.getIntentos()).isEqualTo(1);
        assertThat(entry.getProximoIntento()).isAfter(Instant.now());
        entry.setProximoIntento(Instant.now().minusSeconds(1));
        dispatcher.despachar(1L);
        assertThat(entry.isEnviado()).isTrue();
        assertThat(entry.getUltimoError()).isNull();
        verify(publisher, times(2)).publicarPerfil(eq(evento));
    }

    @Test void eventoConfirmadoNoSeVuelveAPublicar() {
        var entry = new IncentivosOutboxEntry("PERFIL");
        entry.setEnviado(true);
        when(repository.buscarParaEnviar(1L)).thenReturn(Optional.of(entry));
        dispatcher.despachar(1L);
        verifyNoInteractions(publisher);
    }
}
