package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.event.DonanteInactivoPublisher;
import ar.edu.utn.frba.event.dto.DonanteInactivoEvent;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.donanteService.imp.DonanteServiceImp;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonanteServiceImpTest {

    @Test
    void deberiaNotificarDonanteConMasDe20DiasSinInteraccion() {
        DonanteRepository donanteRepository = mock(DonanteRepository.class);
        DonanteInactivoPublisher publisher = mock(DonanteInactivoPublisher.class);
        DonanteServiceImp donanteService = new DonanteServiceImp(donanteRepository, publisher);

        MedioContacto email = new MedioContacto(TipoMedio.EMAIL, "donante@test.com");
        Donante donante = new Donante("Juan Perez", email);
        donante.setId(UUID.randomUUID());
        donante.setUltimaInteraccion(Date.from(Instant.now().minus(21, ChronoUnit.DAYS)));

        when(donanteRepository.findAll()).thenReturn(List.of(donante));

        List<Donante> donantesSinInteraccion = donanteService.donantesSinInteraccionEnLosUltimos20Dias();
        donantesSinInteraccion.forEach(donanteService::notificarDonanteSinInteraccion);

        assertEquals(1, donantesSinInteraccion.size());
        assertEquals(donante, donantesSinInteraccion.getFirst());
        verify(publisher, times(1)).publicarDonanteInactivo(any(DonanteInactivoEvent.class));
    }
}
