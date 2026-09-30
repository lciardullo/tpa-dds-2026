package ar.edu.utn.frba.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;


public class ApiTokenFilter extends OncePerRequestFilter {

  public static final String HEADER = "X-API-Token";
  public static final String ROLE_SERVICE = "ROLE_SERVICE";

  private final byte[] esperado;

  public ApiTokenFilter(String apiToken) {
    this.esperado = (apiToken == null || apiToken.isBlank())
        ? null
        : apiToken.getBytes(StandardCharsets.UTF_8);
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain filterChain) throws ServletException, IOException {

    String recibido = request.getHeader(HEADER);

    // isEqual compara en tiempo constante
    if (esperado != null && recibido != null
        && MessageDigest.isEqual(esperado, recibido.getBytes(StandardCharsets.UTF_8))) {
      var auth = new UsernamePasswordAuthenticationToken(
          "servicio-interno", null, List.of(new SimpleGrantedAuthority(ROLE_SERVICE)));
      SecurityContextHolder.getContext().setAuthentication(auth);
    }

    filterChain.doFilter(request, response);
  }
}
