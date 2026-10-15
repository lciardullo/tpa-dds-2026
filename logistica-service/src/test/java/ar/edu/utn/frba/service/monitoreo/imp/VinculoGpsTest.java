package ar.edu.utn.frba.service.monitoreo.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.service.camionService.imp.CamionServiceImp;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VinculoGpsTest {
    @Test void noPermiteAsignarElMismoGpsADosCamionesYPermiteDesvincular() {
        var repo = mock(CamionRepository.class);
        var servicio = new CamionServiceImp(repo, mock(RutaRepository.class));
        var uno = new Camion("ABC123", 20, 3, 1000); uno.setId(1L); uno.setIdentificadorGps("123");
        var dos = new Camion("DEF456", 20, 3, 1000); dos.setId(2L);
        when(repo.findById(2L)).thenReturn(Optional.of(dos));
        when(repo.findAll()).thenReturn(List.of(uno, dos));
        assertThrows(BusinessException.class, () -> servicio.vincularGps(2L, " 123 "));
        verify(repo, never()).save(any());
        dos.setIdentificadorGps("456");
        when(repo.save(dos)).thenReturn(dos);
        assertNull(servicio.vincularGps(2L, " ").identificadorGps());
        verify(repo).save(dos);
    }
}
