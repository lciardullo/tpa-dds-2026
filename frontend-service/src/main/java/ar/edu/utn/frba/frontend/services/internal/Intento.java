package ar.edu.utn.frba.frontend.services.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

// Ejecuta una llamada a un microservicio y, si falla, loguea y devuelve un valor por defecto:
// una vista no debe romperse porque un servicio esté caído.
public final class Intento {

    private static final Logger log = LoggerFactory.getLogger(Intento.class);

    private Intento() {
    }

    public static <T> T de(String recurso, Supplier<T> llamada, T porDefecto) {
        try {
            T resultado = llamada.get();
            return resultado != null ? resultado : porDefecto;
        } catch (RuntimeException e) {
            log.error("No se pudo obtener '{}': {}", recurso, e.getMessage());
            return porDefecto;
        }
    }
}
