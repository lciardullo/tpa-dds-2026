package ar.edu.utn.frba.frontend.services.internal;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Service
public class WebApiCallerService {

    // Sin timeout, un microservicio colgado dejaría colgada la página. Al vencer, block lanza una RuntimeException
    // que las vistas ya manejan (Intento / ErroresApi).
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;
    private final String apiToken;
    private final String rolEntidad;

    public WebApiCallerService(WebClient webClient, @Value("${API_TOKEN:}") String apiToken,
                               @Value("${seguridad.rol-entidad:ENTIDAD}") String rolEntidad) {
        this.webClient = webClient;
        this.apiToken = apiToken;
        this.rolEntidad = "ROLE_" + rolEntidad.toUpperCase(java.util.Locale.ROOT);
    }

    // El portal actúa como servicio interno al leer y filtra perfiles/donaciones/entregas
    // por el usuario de la sesión antes de renderizar. El secreto nunca llega al navegador.
    // Las escrituras generales conservan el JWT; las del portal tienen métodos explícitos.
    private void autenticarLectura(org.springframework.http.HttpHeaders headers) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !apiToken.isBlank()
                && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DONANTE")
                    || a.getAuthority().equals(rolEntidad))) {
            headers.set("X-API-Token", apiToken);
        }
    }

    private void autenticarServicio(org.springframework.http.HttpHeaders headers) {
        if (apiToken.isBlank()) throw new IllegalStateException("Falta configurar API_TOKEN en el frontend.");
        headers.set("X-API-Token", apiToken);
    }

    // Solo para operaciones del BFF que validan previamente el recurso de la sesión.
    // Nunca se recibe una URL del navegador.
    public <T> T postDelPortal(String url, Object body, Class<T> responseType) {
        exigirRolPortal(false);
        return webClient.post().uri(url).headers(this::autenticarServicio).bodyValue(body)
                .retrieve().bodyToMono(responseType).block(TIMEOUT);
    }

    public <T> T patchDelPortal(String url, Object body, Class<T> responseType) {
        exigirRolPortal(true);
        var request = webClient.patch().uri(url).headers(this::autenticarServicio);
        return (body == null ? request : request.bodyValue(body))
                .retrieve().bodyToMono(responseType).block(TIMEOUT);
    }

    public <T> T patchDeEntidad(String url, Object body, Class<T> responseType) {
        exigirRolPortal(false);
        return webClient.patch().uri(url).headers(this::autenticarServicio).bodyValue(body)
                .retrieve().bodyToMono(responseType).block(TIMEOUT);
    }

    public void deleteDeEntidad(String url) {
        exigirRolPortal(false);
        webClient.delete().uri(url).headers(this::autenticarServicio)
                .retrieve().toBodilessEntity().block(TIMEOUT);
    }

    private void exigirRolPortal(boolean admiteDonante) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getAuthorities().stream().noneMatch(a ->
                a.getAuthority().equals(rolEntidad)
                || (admiteDonante && a.getAuthority().equals("ROLE_DONANTE")))) {
            throw new org.springframework.security.access.AccessDeniedException("Esta acción requiere una sesión del portal.");
        }
    }

    // La landing reduce estas lecturas a estadísticas y entregas públicas antes de renderizar.
    public <T> List<T> getListInterno(String url, Class<T> responseType) {
        return webClient.get().uri(url).headers(this::autenticarServicio)
                .retrieve().bodyToFlux(responseType).collectList().block(TIMEOUT);
    }

    // El registro público valida el formulario antes de crear el perfil con credenciales del BFF.
    public <T> T postInterno(String url, Object body, Class<T> responseType) {
        return webClient.post().uri(url).headers(this::autenticarServicio).bodyValue(body)
                .retrieve().bodyToMono(responseType).block(TIMEOUT);
    }

    public <T> T get(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .headers(this::autenticarLectura)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> List<T> getList(String url, Class<T> responseType) {
        return webClient.get()
                .uri(url)
                .headers(this::autenticarLectura)
                .retrieve()
                .bodyToFlux(responseType)
                .collectList()
                .block(TIMEOUT);
    }

    public <T> List<T> getList(java.net.URI uri, Class<T> responseType) {
        return webClient.get().uri(uri).headers(this::autenticarLectura)
                .retrieve().bodyToFlux(responseType).collectList().block(TIMEOUT);
    }

    public <T> ar.edu.utn.frba.frontend.dto.Pagina<T> getPagina(java.net.URI uri, Class<T> itemType) {
        var tipo = org.springframework.core.ResolvableType.forClassWithGenerics(
                ar.edu.utn.frba.frontend.dto.Pagina.class, itemType);
        org.springframework.core.ParameterizedTypeReference<ar.edu.utn.frba.frontend.dto.Pagina<T>> referencia =
                org.springframework.core.ParameterizedTypeReference.forType(tipo.getType());
        return webClient.get().uri(uri).headers(this::autenticarLectura)
                .retrieve().bodyToMono(referencia).block(TIMEOUT);
    }

    public static org.springframework.web.util.UriComponentsBuilder pagina(String url, int numero, int tamanio) {
        return org.springframework.web.util.UriComponentsBuilder.fromUriString(url)
                .queryParam("pagina", Math.max(0, numero)).queryParam("tamanio", tamanio);
    }

    public <T> T post(String url, Object body, Class<T> responseType) {
        return post(url, body, responseType, TIMEOUT);
    }

    public <T> T post(String url, Object body, Class<T> responseType, Duration timeout) {
        return webClient.post()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(timeout);
    }

    public <T> T postSinBody(String url, Class<T> responseType) {
        return webClient.post()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T patch(String url, Object body, Class<T> responseType) {
        return webClient.patch()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T patchSinBody(String url, Class<T> responseType) {
        return webClient.patch()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public <T> T put(String url, Object body, Class<T> responseType) {
        return webClient.put()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .block(TIMEOUT);
    }

    public void delete(String url) {
        webClient.delete()
                .uri(url)
                .retrieve()
                .bodyToMono(Void.class)
                .block(TIMEOUT);
    }
}
