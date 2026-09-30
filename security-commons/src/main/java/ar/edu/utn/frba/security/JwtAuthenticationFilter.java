package ar.edu.utn.frba.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtTokenValidator jwtTokenValidator;

  public JwtAuthenticationFilter(JwtTokenValidator jwtTokenValidator) {
    this.jwtTokenValidator = jwtTokenValidator;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain filterChain) throws ServletException, IOException {

    String header = request.getHeader("Authorization");
    boolean yaAutenticado = SecurityContextHolder.getContext().getAuthentication() != null;

    if (!yaAutenticado && header != null && header.startsWith("Bearer ")) {
      String token = header.substring(7);

      try {
        Claims claims = jwtTokenValidator.validarYObtenerClaims(token);

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String rol : listaDeStrings(claims, JwtTokenValidator.CLAIM_ROLES)) {
          authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
        }
        for (String permiso : listaDeStrings(claims, JwtTokenValidator.CLAIM_PERMISOS)) {
          authorities.add(new SimpleGrantedAuthority(permiso));
        }

        var auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
      } catch (JwtException | IllegalArgumentException e) {
        SecurityContextHolder.clearContext();
      }
    }

    filterChain.doFilter(request, response);
  }

  /** Un claim ausente se trata como lista vacía (evita NPE). */
  private static List<String> listaDeStrings(Claims claims, String nombre) {
    Object valor = claims.get(nombre);
    List<String> resultado = new ArrayList<>();
    if (valor instanceof List<?> lista) {
      for (Object o : lista) {
        if (o != null) {
          resultado.add(String.valueOf(o));
        }
      }
    }
    return resultado;
  }
}
