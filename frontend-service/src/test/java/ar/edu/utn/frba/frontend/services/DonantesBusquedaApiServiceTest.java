package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class DonantesBusquedaApiServiceTest {
    @Test void conservaEspaciosAcentosYCaracteresEspecialesSinDobleCodificacion() {
        var peticion = new AtomicReference<ClientRequest>();
        var web = WebClient.builder().exchangeFunction(r -> {
            peticion.set(r);
            return Mono.just(ClientResponse.create(HttpStatus.OK).header("Content-Type", "application/json").body("[]").build());
        }).build();
        var api = new DonantesApiService(new WebApiCallerService(web, "", "ENTIDAD"), "http://donantes");
        String texto = "Fundación A & B + Uno";
        assertTrue(api.buscarDonantes(texto).isEmpty());
        assertEquals("/api/v1/donantes/busqueda", peticion.get().url().getPath());
        assertEquals("consulta=" + texto, URLDecoder.decode(peticion.get().url().getRawQuery(), StandardCharsets.UTF_8));
    }
}
