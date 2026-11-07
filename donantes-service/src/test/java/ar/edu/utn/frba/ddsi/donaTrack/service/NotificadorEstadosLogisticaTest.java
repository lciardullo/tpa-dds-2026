package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.eventos.NotificadorEstadosLogistica;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class NotificadorEstadosLogisticaTest {
    @ParameterizedTest @ValueSource(strings = {"", "administracion@example.invalid"})
    void incidenteRegistraAvisoAdministrativoConMotivoYSuCanalConfigurado(String email) {
        var outbox = mock(NotificacionOutbox.class);
        var donantes = mock(DonanteRepository.class);
        var segmento = mock(DonacionSegmentada.class);
        var id = UUID.randomUUID();
        when(segmento.getId()).thenReturn(12L); when(segmento.getIdDonante()).thenReturn(id);
        var donante = new Donante("Donante", new MedioContacto(TipoMedio.EMAIL, "prueba@example.invalid"));
        donante.setId(id);
        when(donantes.findById(id)).thenReturn(Optional.of(donante));
        new NotificadorEstadosLogistica(outbox, donantes, "notificacion.logistica", email).registrar(segmento,
                new EstadoDonacionEvent(UUID.randomUUID().toString(), 12L, 1, "Entrega Fallida", Instant.now(), "Sede cerrada"));
        verify(outbox).guardar(eq("notificacion.logistica"), argThat(aviso -> aviso instanceof NotificadorEstadosLogistica.Aviso a
                && "ADMIN".equals(a.idExterno()) && a.detalle().contains("12") && a.detalle().contains("Sede cerrada")
                && a.medioContacto().getTipo() == (email.isEmpty() ? TipoMedio.PORTAL : TipoMedio.EMAIL)));
    }
}
