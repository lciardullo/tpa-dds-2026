package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.time.Duration;
import java.util.NoSuchElementException;

@Controller
public class ImagenesController {
    private final ImagenesService imagenes;
    private final RestClient cliente;
    public ImagenesController(ImagenesService imagenes, @Value("${imagenes.service-url:http://imagenes-service}") String url) {
        this.imagenes = imagenes;
        var factory = new SimpleClientHttpRequestFactory(); factory.setConnectTimeout(Duration.ofSeconds(3)); factory.setReadTimeout(Duration.ofSeconds(5));
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(factory)
                .requestInterceptor(new ar.edu.utn.frba.observability.ServiceCallLog("imagenes-service")).build();
    }
    @GetMapping("/imagenes/{nombre}") @ResponseBody
    public ResponseEntity<byte[]> obtener(@PathVariable String nombre) {
        try {
            var imagen = imagenes.paraLectura(nombre);
            byte[] bytes = cliente.get().uri("/" + imagen.archivo()).retrieve().body(byte[].class);
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(imagen.contentType()))
                    .cacheControl(imagen.publica() ? CacheControl.maxAge(Duration.ofHours(1)).cachePublic() : CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff").body(bytes);
        } catch (NoSuchElementException e) { return ResponseEntity.notFound().build(); }
        catch (RestClientException e) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build(); }
    }
}
