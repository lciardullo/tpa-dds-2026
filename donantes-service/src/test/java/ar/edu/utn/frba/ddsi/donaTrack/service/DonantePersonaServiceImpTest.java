package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.donanteService.imp.DonantePersonaServiceImp;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DonantePersonaServiceImpTest {

    @Test
    void deberiaActualizarCamposDelDonantePersonaYSincronizarConIncentivos() {
        DonantePersonaRepository donantePersonaRepository = mock(DonantePersonaRepository.class);
        DonanteRepository donanteRepository = mock(DonanteRepository.class);
        IncentivosAdapter incentivosAdapter = mock(IncentivosAdapter.class);
        DonantePersonaServiceImp service = new DonantePersonaServiceImp(
                donantePersonaRepository,
                donanteRepository,
                incentivosAdapter
        );

        Donante donante = new Donante("Juan", new MedioContacto(TipoMedio.EMAIL, "juan@test.com"));
        UUID donanteId = UUID.randomUUID();
        donante.setId(donanteId);
        donante.setDireccion(new Direccion("Vieja", "1", "CABA", "Buenos Aires"));

        DonantePersona persona = new DonantePersona("Juan", "Perez", new Date(), "123", Genero.MASCULINO);
        persona.setDonante(donante);

        when(donantePersonaRepository.findByDonanteId(donanteId)).thenReturn(Optional.of(persona));

        DonantePersonaUpdateRequest request = new DonantePersonaUpdateRequest(
                donanteId,
                "Carlos",
                "Gomez",
                new DireccionRequest("Nueva", "100", "La Plata", "Buenos Aires"),
                "456",
                new Date(1000L),
                Genero.BINARIO,
                new MedioContactoRequest(TipoMedio.EMAIL, "carlos@test.com")
        );

        DonantePersonaResponse response = service.update(request);

        assertEquals("Carlos", response.nombre());
        assertEquals("Gomez", response.apellido());
        assertEquals("456", response.dni());
        assertEquals("carlos@test.com", response.email().valor());
        assertEquals("Nueva", response.direccion().calle());
        verify(donanteRepository).save(donante);
        verify(donantePersonaRepository).save(persona);
        verify(incentivosAdapter).sincronizarDonante(any(), any(), any(), any());
    }
}
