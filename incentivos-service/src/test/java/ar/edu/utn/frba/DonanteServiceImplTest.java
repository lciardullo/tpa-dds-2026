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
import ar.edu.utn.frba.repository.MisionRepository;
import ar.edu.utn.frba.service.Donante.imp.DonanteServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

//public class DonanteServiceImplTest {
//
//    @Test
//    public void deberiaNotificarDonanteCuandoCambiaDeCategoria() {
//        DonanteRepository repository = mock(DonanteRepository.class);
//        MisionRepository misionRepository = mock(MisionRepository.class);
//        IncentivoPublisher incentivoPublisher = mock(IncentivoPublisher.class);
//
//        DonanteServiceImpl service = new DonanteServiceImpl(
//                repository,
//                misionRepository,
//                incentivoPublisher
//        );
//
//        Donante donante = new Donante();
//        donante.setId(1L);
//        donante.setNombre("Lucas");
//        donante.setMedioPreferido(
//                new MedioContacto(TipoMedio.EMAIL, "lucas@mail.com")
//        );
//
//        for (long i = 1; i <= 5; i++) {
//            ProgresoMision progreso = new ProgresoMision();
//            progreso.setEstado(EstadoProgresoMision.COMPLETADA);
//            progreso.setMision(
//                    new TestMision(i, "Mision " + i, "Descripcion")
//            );
//            donante.getProgresosMisiones().add(progreso);
//        }
//
//        boolean categoriaActualizada =
//                service.recalcularCategoria(donante);
//
//        ArgumentCaptor<DonanteIncentivoEvent> captor =
//                ArgumentCaptor.forClass(DonanteIncentivoEvent.class);
//
//        verify(incentivoPublisher, times(1))
//                .publicarCambioCategoria(captor.capture());
//
//        DonanteIncentivoEvent event = captor.getValue();
//
//        assertTrue(categoriaActualizada);
//        assertEquals("TRANSFORMADOR", donante.getCategoriaActual().name());
//        assertEquals("DONANTE_CAMBIO_CATEGORIA", event.tipo());
//    }
//
//    private static class TestMision extends Mision {
//
//        private TestMision(Long id, String nombre, String descripcion) {
//            this.id = id;
//            this.nombre = nombre;
//            this.descripcion = descripcion;
//        }
//
//        @Override
//        public void actualizarProgreso(
//                ProgresoMision progreso,
//                DonacionProcesada donacion
//        ) {
//        }
//    }
//}
