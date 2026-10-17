package ar.edu.utn.frba.frontend.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

// Arma JWTs sin firma válida: alcanza porque el front solo decodifica el payload (ver JwtPayloadParser).
final class JwtTestUtil {

    private JwtTestUtil() {
    }

    static String jwt(String sub, String rolesJson, long expEpochSeconds) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String payload = "{\"sub\":\"" + sub + "\",\"roles\":" + rolesJson + ",\"exp\":" + expEpochSeconds + "}";
        return enc.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + enc.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".firma";
    }
}
