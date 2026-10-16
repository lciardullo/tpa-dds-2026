package ar.edu.utn.frba.frontend.services;

import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.UUID;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class AuthDonantesApiService {
    private final WebClient api;
    private final String base;
    public AuthDonantesApiService(WebClient api, @Value("${services.auth.base-url}") String base) {
        this.api = api; this.base = base;
    }
    public boolean disponible(String email) {
        java.net.URI url = UriComponentsBuilder.fromUriString(base + "/api/auth/donantes/disponibilidad")
                .queryParam("username", "{email}").encode().buildAndExpand(email).toUri();
        Disponibilidad respuesta = api.get().uri(url).retrieve()
                .bodyToMono(Disponibilidad.class).block(Duration.ofSeconds(5));
        if (respuesta == null) throw new IllegalStateException("Auth no respondió");
        return respuesta.disponible();
    }
    public void crear(UUID solicitudId, String nombre, String email, String password) {
        api.post().uri(base + "/api/auth/donantes")
                .bodyValue(new Solicitud(solicitudId, nombre, email, password))
                .retrieve().toBodilessEntity().block(Duration.ofSeconds(5));
    }
    public void crearEntidad(UUID solicitudId, String nombre, String email, String password) {
        api.post().uri(base + "/api/auth/entidades")
                .bodyValue(new Solicitud(solicitudId, nombre, email, password))
                .retrieve().toBodilessEntity().block(Duration.ofSeconds(5));
    }
    public record Disponibilidad(boolean disponible) {}

    public void validarVinculo(String email, String password, boolean entidad) {
        api.post().uri(base + "/api/auth/" + (entidad ? "entidades" : "donantes") + "/validar-vinculo")
                .bodyValue(new Solicitud(null, null, email, password)).retrieve()
                .toBodilessEntity().block(Duration.ofSeconds(5));
    }

    public void validarImportacion(String email) {
        var url = UriComponentsBuilder.fromUriString(base + "/api/auth/donantes/importacion")
                .queryParam("username", "{email}").encode().buildAndExpand(email).toUri();
        api.get().uri(url).retrieve().toBodilessEntity().block(Duration.ofSeconds(5));
    }

    public boolean importar(UUID solicitudId, String nombre, String email, String password) {
        var respuesta = api.post().uri(base + "/api/auth/donantes/importacion")
                .bodyValue(new Solicitud(solicitudId, nombre, email, password)).retrieve()
                .bodyToMono(ImportacionRespuesta.class).block(Duration.ofSeconds(10));
        if (respuesta == null) throw new IllegalStateException("Auth no confirmó la cuenta.");
        return respuesta.credencialesGeneradas();
    }

    public record ImportacionRespuesta(boolean credencialesGeneradas) {}
    public java.util.Map<String, String> validarImportacionLote(java.util.List<String> emails) {
        var resultado = api.post().uri(base + "/api/auth/donantes/importacion/validar-lote").bodyValue(emails).retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<java.util.Map<String, String>>() {}).block(Duration.ofSeconds(30));
        if (resultado == null) throw new IllegalStateException("Auth no confirmó el lote.");
        return resultado;
    }
    public java.util.List<ImportacionFilaResultado> importarLote(java.util.List<Solicitud> filas) {
        var resultado = api.post().uri(base + "/api/auth/donantes/importacion/lote").bodyValue(filas).retrieve()
                .bodyToMono(ImportacionFilaResultado[].class).block(Duration.ofSeconds(60));
        if (resultado == null) throw new IllegalStateException("Auth no confirmó el lote.");
        return java.util.List.of(resultado);
    }
    public record ImportacionFilaResultado(UUID solicitudId, boolean credencialesGeneradas, String error) {}
    public record Solicitud(UUID solicitudId, String nombre, String username, String password) {
        @Override public String toString() { return "Solicitud[solicitudId=" + solicitudId + "]"; }
    }
}
