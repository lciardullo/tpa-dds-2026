package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.DireccionDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.services.geo.GeocodificadorDireccion;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LandingApiServiceTest {
    private final GeocodificadorDireccion geo = mock(GeocodificadorDireccion.class);

    @org.junit.jupiter.api.BeforeEach void sinUbicacionPorDefecto() {
        when(geo.ubicar(any())).thenReturn(Optional.empty());
    }
    @Test void soloExponeFotosConAutorizacionDePublicacion() {
        var api = mock(WebApiCallerService.class);
        String foto = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now(), null, null, 11L, List.of(foto), false),
                new EntregaDTO(2L, "ENTREGADA", LocalDateTime.now(), null, null, 12L, List.of(foto), true)));
        var entregas = new LandingApiService(api, "http://donantes", "http://logistica", geo).obtenerEntregasPublicas();
        assertEquals(1, entregas.stream().filter(e -> e.fotoUrl() == null).count());
        assertEquals(1, entregas.stream().filter(e -> foto.equals(e.fotoUrl())).count());
    }
    @Test void soloSeDestacanEntregasDelUltimoMes() {
        WebApiCallerService api = mock(WebApiCallerService.class);
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now().minusDays(3), null, null, null),
                new EntregaDTO(2L, "ENTREGADA", LocalDateTime.now().minusMonths(2), null, null, null),
                new EntregaDTO(3L, "EN_RUTA", null, null, null, null)));
        LandingApiService landing = new LandingApiService(api, "http://donantes", "http://logistica", geo);
        var entregadas = landing.obtenerEntregasPublicas();
        assertEquals(2, entregadas.size());
        assertEquals(1, landing.destacadas(entregadas).size());
        assertEquals("ultimo-mes", landing.destacadas(entregadas).getFirst().periodo());
    }

    @Test void ubicaLaDireccionRegistradaDeLaEntidadSinPublicarElDomicilioEnElJson() {
        var api = mock(WebApiCallerService.class);
        var direccion = new DireccionDTO("Medrano", "951", "Buenos Aires", "CABA");
        var anterior = new DireccionDTO("Otra calle", "1", "Buenos Aires", "CABA");
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now(),
                        new EntregaDTO.EntidadEntregaDTO(7L, "Comedor", anterior), null, null)));
        when(api.getListInterno("http://donantes/api/v1/entidades-beneficiarias", EntidadBeneficiariaDTO.class))
                .thenReturn(List.of(new EntidadBeneficiariaDTO(7L, "Comedor", null, List.of(), direccion)));
        when(geo.ubicar(direccion)).thenReturn(Optional.of(new GeocodificadorDireccion.Coordenadas(-34.598, -58.420)));
        var landing = new LandingApiService(api, "http://donantes", "http://logistica", geo);
        var entrega = landing.obtenerEntregasPublicas().getFirst();
        assertEquals(-34.598, entrega.lat());
        assertEquals(-58.420, entrega.lng());
        assertEquals("Comedor", entrega.nombre());
        assertFalse(landing.aJsonSeguro(entrega).contains("Medrano"));
        verify(geo, never()).ubicar(anterior);
    }

    @Test void conservaLaEntregaSinInventarCoordenadasSiNoSePuedeUbicar() {
        var api = mock(WebApiCallerService.class);
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now(), null, null, null)));
        var landing = new LandingApiService(api, "http://donantes", "http://logistica", geo);
        var entregas = landing.obtenerEntregasPublicas();
        assertEquals(1, entregas.size());
        assertNull(entregas.getFirst().lat());
        assertNull(entregas.getFirst().lng());
        assertEquals(1, landing.destacadas(entregas).size());
        assertEquals("1", landing.obtenerEstadisticas(entregas).donacionesEntregadas());
    }

    @Test void siDonantesNoRespondeUsaElDomicilioIncluidoEnLaEntrega() {
        var api = mock(WebApiCallerService.class);
        var direccion = new DireccionDTO("Medrano", "951", "Buenos Aires", "CABA");
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of(
                new EntregaDTO(1L, "ENTREGADA", LocalDateTime.now(),
                        new EntregaDTO.EntidadEntregaDTO(7L, "Comedor", direccion), null, null)));
        when(api.getListInterno("http://donantes/api/v1/entidades-beneficiarias", EntidadBeneficiariaDTO.class))
                .thenThrow(new IllegalStateException("No disponible"));
        when(geo.ubicar(direccion)).thenReturn(Optional.of(new GeocodificadorDireccion.Coordenadas(-34.598, -58.420)));
        var entrega = new LandingApiService(api, "http://donantes", "http://logistica", geo).obtenerEntregasPublicas().getFirst();
        assertEquals(-34.598, entrega.lat());
    }

    @Test void sinEntregasNoConsultaDireccionesNiGeocodifica() {
        var api = mock(WebApiCallerService.class);
        when(api.getListInterno("http://logistica/api/v1/entregas", EntregaDTO.class)).thenReturn(List.of());
        assertTrue(new LandingApiService(api, "http://donantes", "http://logistica", geo).obtenerEntregasPublicas().isEmpty());
        verifyNoInteractions(geo);
        verify(api, never()).getListInterno("http://donantes/api/v1/entidades-beneficiarias", EntidadBeneficiariaDTO.class);
    }
}
