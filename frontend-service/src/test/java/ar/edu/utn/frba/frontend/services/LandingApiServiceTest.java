package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LandingApiServiceTest {
    @Test void soloExponeFotosConAutorizacionDePublicacion() {
        var api = mock(WebApiCallerService.class);
        String foto = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now(), null, null, 11L, List.of(foto), false),
                new EntregaDTO(2L, "ENTREGADA", LocalDateTime.now(), null, null, 12L, List.of(foto), true)));
        var entregas = new LandingApiService(api, "http://donantes", "http://logistica").obtenerEntregasPublicas();
        assertEquals(1, entregas.stream().filter(e -> e.fotoUrl() == null).count());
        assertEquals(1, entregas.stream().filter(e -> foto.equals(e.fotoUrl())).count());
    }
    @Test void soloSeDestacanEntregasDelUltimoMes() {
        WebApiCallerService api = mock(WebApiCallerService.class);
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now().minusDays(3), null, null, null),
                new EntregaDTO(2L, "ENTREGADA", LocalDateTime.now().minusMonths(2), null, null, null),
                new EntregaDTO(3L, "EN_RUTA", null, null, null, null)));
        LandingApiService landing = new LandingApiService(api, "http://donantes", "http://logistica");
        var entregadas = landing.obtenerEntregasPublicas();
        assertEquals(2, entregadas.size());
        assertEquals(1, landing.destacadas(entregadas).size());
        assertEquals("ultimo-mes", landing.destacadas(entregadas).getFirst().periodo());
    }
}
