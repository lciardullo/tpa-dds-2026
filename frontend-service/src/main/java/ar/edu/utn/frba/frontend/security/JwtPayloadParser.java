package ar.edu.utn.frba.frontend.security;

import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

// Solo DECODIFICA el payload del JWT; no valida la firma. El front no tiene JWT_SECRET (lo tiene
// el auth-service, que ya validó las credenciales al emitir el token). Quien verifica la firma
// es cada microservicio cuando recibe el Bearer. Acá solo leemos sub, roles y exp para la UI.
@Component
public class JwtPayloadParser {

    private final JsonMapper mapper = JsonMapper.builder().build();

    public TokenInfo parsear(String jwt) {
        if (jwt == null) {
            throw new IllegalArgumentException("Token vacío");
        }
        String[] partes = jwt.split("\\.");
        if (partes.length != 3) {
            throw new IllegalArgumentException("El token no tiene formato JWT");
        }
        try {
            byte[] json = Base64.getUrlDecoder().decode(partes[1]);
            JsonNode payload = mapper.readTree(new String(json, StandardCharsets.UTF_8));

            String username = payload.path("sub").asString("");
            if (username.isBlank() || !payload.hasNonNull("exp")) {
                throw new IllegalArgumentException("El token no trae sub o exp");
            }
            List<String> roles = new ArrayList<>();
            payload.path("roles").forEach(rol -> roles.add(rol.asString()));

            return new TokenInfo(username, List.copyOf(roles), Instant.ofEpochSecond(payload.path("exp").asLong()));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("No se pudo leer el token", e);
        }
    }
}