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
import ar.edu.utn.frba.event.DonanteIncentivoEvent;
import ar.edu.utn.frba.event.IncentivoPublisher;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.service.mision.imp.MisionServiceImp;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class MisionServiceImpTest {

    @Test
    public void deberiaNotificarDonanteCuandoCompletaUnaMision() {
        DonanteJpaRepository repository = mock(DonanteJpaRepository.class);
        DonanteService donanteService = mock(DonanteService.class);
        IncentivoPublisher incentivoPublisher = mock(IncentivoPublisher.class);

        MisionServiceImp service = new MisionServiceImp(
                repository,
                donanteService,
                incentivoPublisher
        );

        Donante donante = new Donante();
        UUID donanteId = UUID.randomUUID();
        donante.setDonanteId(donanteId);
        donante.setNombre("Lucas");
        donante.setCategoriaActual(ar.edu.utn.frba.domain.enumeracion.CategoriaDonante.COLABORADOR);
        donante.setMedioPreferido(
                new MedioContacto(TipoMedio.EMAIL, "lucas@mail.com")
        );

        ProgresoMision progreso = new ProgresoMision();
        progreso.setEstado(EstadoProgresoMision.EN_PROGRESO);
        progreso.setMision(
                new TestMision(10L, "Mision 1", "Descripcion")
        );
        progreso.getMision().setActiva(true);
        progreso.getMision().setCategoria(ar.edu.utn.frba.domain.enumeracion.CategoriaDonante.COLABORADOR);
        progreso.setObjetivo(1);

        donante.getProgresosMisiones().add(progreso);

        when(repository.buscarParaActualizar(donanteId))
                .thenReturn(Optional.of(donante));

        service.completarMisionDeUnDonante(donanteId, 10L);

        ArgumentCaptor<DonanteIncentivoEvent> captor =
                ArgumentCaptor.forClass(DonanteIncentivoEvent.class);

        verify(incentivoPublisher, times(1))
                .publicarMisionCumplida(captor.capture());

        DonanteIncentivoEvent event = captor.getValue();

        assertEquals(donanteId.toString(), event.idExterno());
        assertEquals("Lucas", event.nombre());
        assertEquals("DONANTE_MISION_CUMPLIDA", event.tipo());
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
