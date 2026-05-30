package ar.edu.utn.frba;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.service.mision.imp.MisionServiceImp;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class MisionServiceImpTest {

    @Test
    public void deberiaNotificarDonanteCuandoCompletaUnaMision() {
        DonanteRepository repository = mock(DonanteRepository.class);
        DonanteService donanteService = mock(DonanteService.class);
        NotificacionClient notificacionClient = mock(NotificacionClient.class);

        MisionServiceImp service = new MisionServiceImp(
                repository,
                donanteService,
                notificacionClient
        );

        Donante donante = new Donante();
        donante.setId(1L);
        donante.setNombre("Lucas");
        donante.setMedioPreferido(
                new MedioContacto(TipoMedio.EMAIL, "lucas@mail.com")
        );

        ProgresoMision progreso = new ProgresoMision();
        progreso.setEstado(EstadoProgresoMision.EN_PROGRESO);
        progreso.setMision(
                new TestMision(10L, "Mision 1", "Descripcion")
        );

        donante.getProgresosMisiones().add(progreso);

        when(repository.findById(1L))
                .thenReturn(Optional.of(donante));

        service.completarMisionDeUnDonante(1L, 10L);

        ArgumentCaptor<NotificationCreateRequest> captor =
                ArgumentCaptor.forClass(NotificationCreateRequest.class);

        verify(notificacionClient, times(1))
                .crearNotificacion(captor.capture());

        NotificationCreateRequest request = captor.getValue();

        assertEquals("1", request.idExterno());
        assertEquals("Lucas", request.nombre());
        assertEquals("DONANTE_MISION_CUMPLIDA", request.tipo());
    }

    private static class TestMision extends Mision {

        private TestMision(Long id, String nombre, String descripcion) {
            this.id = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
        }

        @Override
        public void actualizarProgreso(
                ProgresoMision progreso,
                DonacionProcesada donacion
        ) {
        }
    }
}
