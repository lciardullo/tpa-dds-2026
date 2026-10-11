package ar.edu.utn.frba.frontend.security;

import java.time.Instant;
import java.util.List;

// Datos del access token que el front necesita (usuario, roles y vencimiento).
// Los roles vienen sin prefijo ("ADMIN", "DONANTE"); el prefijo ROLE_ se agrega al armar las authorities.
public record TokenInfo(String username, List<String> roles, Instant expiracion) implements java.io.Serializable {

    public boolean venceEn(java.time.Duration margen) {
        return !Instant.now().plus(margen).isBefore(expiracion);
    }
}