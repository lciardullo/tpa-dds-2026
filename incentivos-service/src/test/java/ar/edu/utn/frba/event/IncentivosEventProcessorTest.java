package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.repository.imp.*;
import ar.edu.utn.frba.service.Donante.DonanteService;
import ar.edu.utn.frba.service.eventos.IncentivosEventProcessor;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class IncentivosEventProcessorTest {
    final EventoIncentivosProcesadoRepository eventos = mock(EventoIncentivosProcesadoRepository.class);
    final DonanteJpaRepository donantes = mock(DonanteJpaRepository.class);
    final DonanteService servicio = mock(DonanteService.class);
    final IncentivosEventProcessor processor = new IncentivosEventProcessor(eventos, donantes, servicio);
    final UUID donanteId = UUID.randomUUID();

    IncentivosEvent evento(String tipo, long version) {
        return new IncentivosEvent(UUID.randomUUID(), version, tipo, donanteId, "Donante nuevo",
                "PERSONA_HUMANA", new MedioContacto(TipoMedio.EMAIL, "rabbit@example.invalid"),
                42L, 7L, "Alimentos", 1, BigDecimal.TEN, "REGISTRADA", LocalDateTime.now());
    }

    @Test void duplicadoNoIncrementaMetricas() {
        var e = evento("DONACION", 2);
        when(eventos.existsById(e.eventoId())).thenReturn(true);
        processor.procesar(e);
        verifyNoInteractions(donantes, servicio);
        verify(eventos, never()).saveAndFlush(any());
    }

    @Test void donacionAntesDelPerfilCreaPerfilAntesDeContabilizar() {
        var e = evento("DONACION", 2);
        var perfil = new Donante();
        when(donantes.buscarParaActualizar(donanteId)).thenReturn(Optional.empty());
        when(donantes.findByDonanteId(donanteId)).thenReturn(Optional.of(perfil));
        processor.procesar(e);
        var orden = inOrder(servicio);
        orden.verify(servicio).sincronizarPerfil(eq(donanteId), eq("Donante nuevo"), any(), any());
        orden.verify(servicio).procesarDonacion(any(DonacionProcesada.class));
        assertEquals(2, perfil.getUltimaVersionPerfil());
    }

    @Test void perfilViejoNoSobrescribeNombreNuevo() {
        var perfil = new Donante();
        perfil.setUltimaVersionPerfil(20);
        perfil.setNombre("Nombre actualizado");
        when(donantes.buscarParaActualizar(donanteId)).thenReturn(Optional.of(perfil));
        processor.procesar(evento("PERFIL", 10));
        verifyNoInteractions(servicio);
        assertEquals("Nombre actualizado", perfil.getNombre());
    }

    @Test void donacionConPerfilViejoIgualmenteSeContabiliza() {
        var perfil = new Donante();
        perfil.setUltimaVersionPerfil(20);
        when(donantes.buscarParaActualizar(donanteId)).thenReturn(Optional.of(perfil));
        processor.procesar(evento("DONACION", 10));
        verify(servicio, never()).sincronizarPerfil(any(), any(), any(), any());
        verify(servicio).procesarDonacion(any());
    }

    @Test void eventoInvalidoSeRechazaAntesDeModificarLaBase() {
        assertThrows(IllegalArgumentException.class, () -> processor.procesar(evento("OTRO", 1)));
        verifyNoInteractions(eventos, donantes, servicio);
    }

    @Test void jsonDelProductorToleraCamposAdicionalesDelMedioDeContacto() {
        var e = evento("PERFIL", 1);
        var converter = new org.springframework.amqp.support.converter.JacksonJsonMessageConverter();
        var message = converter.toMessage(e, new org.springframework.amqp.core.MessageProperties());
        String json = new String(message.getBody(), java.nio.charset.StandardCharsets.UTF_8);
        json = json.replace("\"medioPreferido\":{", "\"medioPreferido\":{\"id\":1,\"preferido\":true,");
        var entrada = new org.springframework.amqp.core.Message(json.getBytes(java.nio.charset.StandardCharsets.UTF_8), message.getMessageProperties());
        var recibido = (IncentivosEvent) converter.fromMessage(entrada);
        assertEquals(e.donanteId(), recibido.donanteId());
        assertEquals("rabbit@example.invalid", recibido.medioPreferido().getValor());
    }
}
