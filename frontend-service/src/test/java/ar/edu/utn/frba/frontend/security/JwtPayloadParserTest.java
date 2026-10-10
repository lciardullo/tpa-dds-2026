package ar.edu.utn.frba.frontend.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtPayloadParserTest {

    private final JwtPayloadParser parser = new JwtPayloadParser();

    private static String jwt(String payloadJson) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        return enc.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8))
                + "." + enc.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8))
                + ".firma";
    }

    @Test
    void leeUsuarioRolesYVencimiento() {
        TokenInfo info = parser.parsear(jwt(
                "{\"sub\":\"ana\",\"iss\":\"auth-service\",\"roles\":[\"DONANTE\"],\"permisos\":[],\"exp\":4102444800}"));

        assertEquals("ana", info.username());
        assertEquals(java.util.List.of("DONANTE"), info.roles());
        assertEquals(Instant.ofEpochSecond(4102444800L), info.expiracion());
    }

    @Test
    void detectaTokenPorVencer() {
        long enDiezSegundos = Instant.now().getEpochSecond() + 10;
        TokenInfo info = parser.parsear(jwt("{\"sub\":\"ana\",\"roles\":[],\"exp\":" + enDiezSegundos + "}"));

        assertTrue(info.venceEn(java.time.Duration.ofSeconds(30)));
    }

    @Test
    void rechazaTokensInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> parser.parsear("no-es-un-jwt"));
        assertThrows(IllegalArgumentException.class, () -> parser.parsear(jwt("{\"roles\":[]}")));
    }
}