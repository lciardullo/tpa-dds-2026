package ar.edu.utn.frba;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.event.IncentivoPublisher;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.MisionRepositoryImp;
import ar.edu.utn.frba.repository.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.service.Donante.imp.DonanteServiceImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

//class DonanteSyncTest {
//
//    @Test
//    void deberiaSincronizarPerfilYBuscarPorDonanteIdExterno() {
//        DonanteRepository repository = new DonanteRepository();
//        MisionRepositoryImp misionRepository = new MisionRepositoryImp();
//        IncentivoPublisher incentivoPublisher = mock(IncentivoPublisher.class);
//        DonanteServiceImpl service = new DonanteServiceImpl(repository, misionRepository, incentivoPublisher);
//
//
//        service.sincronizarPerfil(
//                7L,
//                "Juan Perez",
//                TipoDonante.PERSONA_HUMANA,
//                new MedioContacto(TipoMedio.EMAIL, "juan@test.com")
//        );
//
//        Donante perfil = repository.findById(7L).orElseThrow();
//
//        assertEquals(7L, perfil.getDonanteId());
//        assertEquals("Juan Perez", perfil.getNombre());
//        assertEquals(TipoDonante.PERSONA_HUMANA, perfil.getTipoDonante());
//        assertEquals(BigDecimal.ZERO, perfil.getImpactoAcumulado());
//        assertNotNull(perfil.getCategoriaActual());
//    }
//}
