package ar.edu.utn.frba.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class SecurityCommonsAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public JwtTokenValidator jwtTokenValidator(@Value("${jwt.secret}") String secret) {
    return new JwtTokenValidator(secret);
  }

  @Bean
  @ConditionalOnMissingBean
  public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator validator) {
    return new JwtAuthenticationFilter(validator);
  }

  @Bean
  @ConditionalOnMissingBean
  public ApiTokenFilter apiTokenFilter(@Value("${security.api-token:}") String apiToken) {
    return new ApiTokenFilter(apiToken);
  }

  // Spring Boot registra por su cuenta cualquier bean Filter en el contenedor servlet.
  // Los desactivamos ahí: solo deben correr dentro de la cadena de Spring Security.
  @Bean
  public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
    FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
    registration.setEnabled(false);
    return registration;
  }

  @Bean
  public FilterRegistrationBean<ApiTokenFilter> apiTokenFilterRegistration(ApiTokenFilter filter) {
    FilterRegistrationBean<ApiTokenFilter> registration = new FilterRegistrationBean<>(filter);
    registration.setEnabled(false);
    return registration;
  }
}
