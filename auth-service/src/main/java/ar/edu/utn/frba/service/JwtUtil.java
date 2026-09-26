package ar.edu.utn.frba.service;

import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.entities.Permiso;
import ar.edu.utn.frba.entities.Rol;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_PERMISOS = "permisos";
    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_REFRESH = "refresh";
    private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000;
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000;
    private final Key key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generarAccessToken(Usuario usuario) {
        return Jwts.builder().setSubject(usuario.getNombreDeUsuario()).setIssuer("auth-service")
                .claim(CLAIM_ROLES, usuario.getRoles().stream().map(Rol::getNombre).toList())
                .claim(CLAIM_PERMISOS, usuario.getRoles().stream()
                        .flatMap(rol -> rol.getPermisos().stream())
                        .map(Permiso::getNombre)
                        .distinct()
                        .toList())
                .setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
                .signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public String generarRefreshToken(String username) {
        return Jwts.builder().setSubject(username).setIssuer("auth-service")
                .setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .claim(CLAIM_TYPE, TYPE_REFRESH).signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public Claims parsearClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }
}
