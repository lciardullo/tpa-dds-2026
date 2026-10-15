package ar.edu.utn.frba.integration.traccar;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

// Contrato JSON del reenvio de posiciones de Traccar; no forma parte del dominio.
@JsonIgnoreProperties(ignoreUnknown = true)
public record PosicionTraccarRequest(Dispositivo device, Posicion position) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Dispositivo(String uniqueId) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Posicion(Boolean valid, Double latitude, Double longitude,
                           Double speed, Instant fixTime) { }
}
