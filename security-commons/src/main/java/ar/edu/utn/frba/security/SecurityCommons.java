package ar.edu.utn.frba.security;

import jakarta.servlet.DispatcherType;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


public final class SecurityCommons {

  public static final String[] RUTAS_DOCUMENTACION = {"/swagger-ui/**", "/v3/api-docs/**"};
  public static final String RUTA_HEALTH = "/actuator/health";

  private SecurityCommons() {
  }

  public static HttpSecurity configurarBase(HttpSecurity http,
                                            JwtAuthenticationFilter jwtFilter,
                                            ApiTokenFilter apiTokenFilter) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(e -> e.authenticationEntryPoint(
            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .authorizeHttpRequests(auth -> auth
            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
            .requestMatchers(RUTA_HEALTH).permitAll()
            .requestMatchers(RUTAS_DOCUMENTACION).permitAll())
        .addFilterBefore(apiTokenFilter, UsernamePasswordAuthenticationFilter.class)
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
  }
}
