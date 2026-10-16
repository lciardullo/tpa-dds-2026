package ar.edu.utn.frba.frontend.services.geo;

import ar.edu.utn.frba.frontend.dto.DireccionDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class NominatimGeocodificadorTest {
    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://geo.test");
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
    private final NominatimGeocodificador geo = new NominatimGeocodificador(builder.build());
    private final DireccionDTO direccion = new DireccionDTO("Medrano", "951", "Buenos Aires", "CABA");

    @Test void consultaLaDireccionCompletaYReutilizaElResultado() {
        servidor.expect(requestTo(org.hamcrest.Matchers.startsWith("https://geo.test/search?")))
                .andExpect(queryParam("street", "951%20Medrano"))
                .andExpect(queryParam("city", "Buenos%20Aires"))
                .andExpect(queryParam("state", "CABA"))
                .andExpect(queryParam("countrycodes", "ar"))
                .andRespond(withSuccess("[{\"lat\":\"-34.598\",\"lon\":\"-58.420\",\"display_name\":\"Medrano\"}]", MediaType.APPLICATION_JSON));
        var resultado = geo.ubicar(direccion).orElseThrow();
        assertEquals(-34.598, resultado.latitud());
        assertEquals(-58.420, resultado.longitud());
        assertEquals(resultado, geo.ubicar(direccion).orElseThrow());
        servidor.verify();
    }

    @Test void noInventaUnPuntoCuandoNoHayResultados() {
        servidor.expect(anything()).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        assertTrue(geo.ubicar(direccion).isEmpty());
        assertTrue(geo.ubicar(direccion).isEmpty());
        servidor.verify();
    }

    @Test void toleraLaCaidaDelProveedorYNoRepiteLaConsultaInmediatamente() {
        servidor.expect(anything()).andRespond(withServerError());
        assertTrue(geo.ubicar(direccion).isEmpty());
        assertTrue(geo.ubicar(direccion).isEmpty());
        servidor.verify();
    }

    @Test void rechazaCoordenadasInvalidas() {
        servidor.expect(anything()).andRespond(withSuccess("[{\"lat\":\"NaN\",\"lon\":\"-58\"}]", MediaType.APPLICATION_JSON));
        assertTrue(geo.ubicar(direccion).isEmpty());
        servidor.verify();
    }

    @Test void noConsultaDireccionesAusentesOIncompletas() {
        assertTrue(geo.ubicar(null).isEmpty());
        assertTrue(geo.ubicar(new DireccionDTO("Medrano", "", "Buenos Aires", "CABA")).isEmpty());
        servidor.verify();
    }
}
