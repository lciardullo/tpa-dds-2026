package ar.edu.utn.frba.config;

import ar.edu.utn.frba.security.ApiTokenFilter;
import ar.edu.utn.frba.security.JwtAuthenticationFilter;
import ar.edu.utn.frba.security.SecurityCommons;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http,
                                         JwtAuthenticationFilter jwtFilter,
                                         ApiTokenFilter apiTokenFilter) throws Exception {
    SecurityCommons.configurarBase(http, jwtFilter, apiTokenFilter)
        .authorizeHttpRequests(auth -> auth
            // Callback del planificador externo: no usa JWT, se protege con la firma HMAC
            .requestMatchers(HttpMethod.POST, "/api/v1/logistica/planificador/callback").permitAll()
            .anyRequest().authenticated());

    return http.build();
  }
}