package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.security.AccesoDenegadoHandler;
import ar.edu.utn.frba.frontend.security.AuthServiceAuthenticationProvider;
import ar.edu.utn.frba.frontend.security.AuthServiceLogoutHandler;
import ar.edu.utn.frba.frontend.security.LoginFailureHandler;
import ar.edu.utn.frba.frontend.security.LoginSuccessHandler;
import ar.edu.utn.frba.frontend.security.RolesProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// La protección real está acá: las vistas con sec:authorize solo ocultan opciones, pero quien
// decide si una ruta se puede abrir es esta cadena, según los roles del JWT del auth-service.
@Configuration
@EnableConfigurationProperties(RolesProperties.class)
public class SecurityConfig {

    static final String COOKIE_SESION = "DONATRACK_FRONT_SID";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            AuthServiceAuthenticationProvider authProvider,
                                            LoginSuccessHandler successHandler,
                                            LoginFailureHandler failureHandler,
                                            AuthServiceLogoutHandler logoutHandler,
                                            AccesoDenegadoHandler accesoDenegado,
                                            RolesProperties roles) throws Exception {
        http
                .authenticationProvider(authProvider)
                .authorizeHttpRequests(auth -> auth
                        // Públicas: landing (con el mapa de donaciones entregadas), legal, acceso y estáticos.
                        // "/403" y "/error" tienen que ser públicas porque Spring hace un forward a ellas.
                        .requestMatchers("/registro", "/registro/**").denyAll()
                        .requestMatchers("/admin/donaciones/entregas/*/fotos").denyAll()
                        .requestMatchers("/", "/legal", "/login", "/cambiar-password", "/error", "/403",
                                  "/css/**", "/js/**", "/imagenes/**", "/favicon.ico").permitAll()
                        .requestMatchers("/admin/**", "/donantes/**").hasRole(RolesProperties.ADMIN)
                        .requestMatchers("/donante/**").hasRole(RolesProperties.DONANTE)
                        .requestMatchers("/beneficiaria/**").hasRole(roles.rolEntidad().toUpperCase())
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(successHandler)
                        .failureHandler(failureHandler))
                .logout(logout -> logout
                        // Solo POST: un GET no puede cerrar la sesión (evita logout por un <img>). Se fija explícito
                        // para no depender del CSRF (Spring acepta cualquier método en el logout si CSRF está apagado).
                        .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/logout"))
                        .addLogoutHandler(logoutHandler)
                        .invalidateHttpSession(true)
                        .deleteCookies(COOKIE_SESION)
                        .logoutSuccessUrl("/login?salio"))
                // Session fixation: al autenticarse se cambia el id de la sesión (los atributos, incluidos
                // los tokens, se conservan), así un id previo conocido por un atacante deja de servir.
                .sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()))
                .exceptionHandling(ex -> ex.accessDeniedHandler(accesoDenegado))
                // CSRF: todo POST necesita el token. Se guarda en la sesión del servidor (no en una cookie legible
                // por JS) y Thymeleaf lo agrega como <input type="hidden" name="_csrf"> en cada <form th:action>.
                // Sumado a SameSite=Lax de la cookie, un sitio externo no puede disparar acciones del usuario.
                .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
                .httpBasic(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
