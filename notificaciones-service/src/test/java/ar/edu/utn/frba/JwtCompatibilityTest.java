package ar.edu.utn.frba;

import ar.edu.utn.frba.security.JwtTokenValidator;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Exercises the real dependency graph, including the Twilio SDK. */
class JwtCompatibilityTest {
    @Test void validatesAnAuthTokenWithTheNotificationRuntimeDependencies() {
        String secret = "test-only-secret-with-at-least-32-bytes";
        String token = Jwts.builder()
                .setIssuer(JwtTokenValidator.ISSUER)
                .setSubject("test-account")
                .claim(JwtTokenValidator.CLAIM_TYPE, JwtTokenValidator.TYPE_ACCESS)
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
        assertEquals("test-account", new JwtTokenValidator(secret).validarYObtenerClaims(token).getSubject());
    }
}
