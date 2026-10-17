package ar.edu.utn.frba.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.security.Key;


public class JwtTokenValidator {

  public static final String CLAIM_ROLES = "roles";
  public static final String CLAIM_PERMISOS = "permisos";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_ACCESS = "access";
  public static final String ISSUER = "auth-service";

  private final Key key;

  public JwtTokenValidator(String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public Claims validarYObtenerClaims(String token) {
    Claims claims = Jwts.parserBuilder()
        .requireIssuer(ISSUER)
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();

    if (!TYPE_ACCESS.equals(claims.get(CLAIM_TYPE, String.class))) {
      throw new JwtException("El token no es un access token válido");
    }

    return claims;
  }
}
