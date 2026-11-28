package ar.edu.utn.frba.frontend.services.geo;

import ar.edu.utn.frba.frontend.dto.DireccionDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class NominatimGeocodificador implements GeocodificadorDireccion {
    private static final Logger log = LoggerFactory.getLogger(NominatimGeocodificador.class);
    private static final int MAX_DIRECCIONES = 1000;
    private final RestClient cliente;
    private final Map<DireccionDTO, ResultadoCache> cache = new LinkedHashMap<>();
    private long proximaConsulta;

    @Autowired
    public NominatimGeocodificador(
            @Value("${mapa.geocodificacion.url:https://nominatim.openstreetmap.org}") String url) {
        this(crearCliente(url));
    }

    NominatimGeocodificador(RestClient cliente) {
        this.cliente = cliente;
    }

    private static RestClient crearCliente(String url) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder().baseUrl(url).requestFactory(factory)
                .requestInterceptor(new ar.edu.utn.frba.observability.ServiceCallLog("geocodificacion"))
                .defaultHeader("User-Agent", "DonaTrack/1.0 (mapa de entregas)")
                .build();
    }

    // Serializa las consultas y respeta el máximo de una por segundo de Nominatim.
    // La clave incluye la dirección completa: una corrección de domicilio invalida el resultado anterior.
    @Override
    public synchronized Optional<Coordenadas> ubicar(DireccionDTO direccion) {
        if (direccion == null || vacio(direccion.calle()) || vacio(direccion.numero())
                || vacio(direccion.ciudad()) || vacio(direccion.provincia())) return Optional.empty();
        var guardado = cache.get(direccion);
        if (guardado != null && Instant.now().isBefore(guardado.vence())) return guardado.coordenadas();

        Optional<Coordenadas> resultado;
        try {
            long espera = proximaConsulta - System.nanoTime();
            if (espera > 0) Thread.sleep(Duration.ofNanos(espera));
            proximaConsulta = System.nanoTime() + Duration.ofMillis(1100).toNanos();
            var lugares = cliente.get().uri(uri -> uri.path("/search")
                    .queryParam("format", "jsonv2")
                    .queryParam("street", "{calle}")
                    .queryParam("city", "{ciudad}")
                    .queryParam("state", "{provincia}")
                    .queryParam("countrycodes", "ar").queryParam("limit", 1)
                    .build(direccion.numero().trim() + " " + direccion.calle().trim(),
                            direccion.ciudad().trim(), direccion.provincia().trim()))
                    .retrieve().body(Lugar[].class);
            resultado = lugares == null || lugares.length == 0 ? Optional.empty()
                    : Optional.of(new Coordenadas(Double.parseDouble(lugares[0].lat()),
                            Double.parseDouble(lugares[0].lon())));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (RuntimeException e) {
            log.error("No se pudo geocodificar una dirección del mapa público: {}", e.getClass().getSimpleName());
            resultado = Optional.empty();
        }
        if (cache.size() >= MAX_DIRECCIONES) cache.remove(cache.keySet().iterator().next());
        cache.put(direccion, new ResultadoCache(resultado,
                Instant.now().plus(resultado.isPresent() ? Duration.ofDays(1) : Duration.ofMinutes(5))));
        return resultado;
    }

    private boolean vacio(String texto) { return texto == null || texto.isBlank(); }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    record Lugar(String lat, String lon) {}
    private record ResultadoCache(Optional<Coordenadas> coordenadas, Instant vence) {}
}
