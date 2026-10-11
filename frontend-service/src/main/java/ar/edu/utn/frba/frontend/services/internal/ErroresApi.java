package ar.edu.utn.frba.frontend.services.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClientResponseException;

// Convierte una falla al llamar a un microservicio en un mensaje para mostrar al usuario.
public final class ErroresApi {

    private static final Logger log = LoggerFactory.getLogger(ErroresApi.class);

    private ErroresApi() {
    }

    public static String mensaje(RuntimeException e, String servicio) {
        if (e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        if (e instanceof WebClientResponseException respuesta) {
            log.warn("{} respondió {}", servicio, respuesta.getStatusCode());
            return "El servicio rechazó la operación (" + respuesta.getStatusCode().value() + "). Revisá los datos e intentá de nuevo.";
        }
        log.warn("No se pudo llamar a {}: {}", servicio, e.getMessage());
        return "No pudimos comunicarnos con " + servicio + ". Intentá nuevamente en unos minutos.";
    }
}
