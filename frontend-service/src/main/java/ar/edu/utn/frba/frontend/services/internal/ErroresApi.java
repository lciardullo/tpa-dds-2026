package ar.edu.utn.frba.frontend.services.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClientResponseException;

// Convierte una falla al llamar a un microservicio en un mensaje para mostrar al usuario.
public final class ErroresApi {

    private static final Logger log = LoggerFactory.getLogger(ErroresApi.class);

    private ErroresApi() {
    }

    public static String mensajeAsignacion(RuntimeException e) {
        if (e instanceof WebClientResponseException respuesta
                && (respuesta.getStatusCode().value() == 409 || respuesta.getStatusCode().value() == 404)) {
            try {
                var body = tools.jackson.databind.json.JsonMapper.builder().build().readTree(respuesta.getResponseBodyAsString());
                var mensaje = body.get("mensaje");
                if (mensaje != null && mensaje.isString() && !mensaje.asString().isBlank()) return mensaje.asString();
            } catch (tools.jackson.core.JacksonException ignored) {
                // Una respuesta sin JSON usa el mensaje genérico.
            }
        }
        return mensaje(e, "el servicio de asignación");
    }

    public static String mensaje(RuntimeException e, String servicio) {
        if (e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        if (e instanceof WebClientResponseException respuesta) {
            log.error("{} respondió {}", servicio, respuesta.getStatusCode());
            return "El servicio rechazó la operación (" + respuesta.getStatusCode().value() + "). Revisá los datos e intentá de nuevo.";
        }
        log.error("No se pudo llamar a {}: {}", servicio, e.getMessage());
        return "No pudimos comunicarnos con " + servicio + ". Intentá nuevamente en unos minutos.";
    }

    public static String mensajeGestion(RuntimeException e, String servicio) {
        if (e instanceof WebClientResponseException respuesta
                && (respuesta.getStatusCode().value() == 400 || respuesta.getStatusCode().value() == 404
                    || respuesta.getStatusCode().value() == 409)) {
            try {
                var body = tools.jackson.databind.json.JsonMapper.builder().build().readTree(respuesta.getResponseBodyAsString());
                for (String campo : java.util.List.of("mensaje", "reason", "detail", "message")) {
                    var valor = body.get(campo);
                    if (valor != null && valor.isString() && !valor.asString().isBlank()) return valor.asString();
                }
            } catch (tools.jackson.core.JacksonException ignored) { }
        }
        return mensaje(e, servicio);
    }
}
