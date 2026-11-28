package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.TokenResponseDTO;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

// Las credenciales no se validan en el front: se las mandamos al auth-service. Si las acepta,
// guardamos los tokens en la sesión del servidor (SesionUsuario). Un único rol del JWT queda
// activo como authority; el selector permite elegir otro de los roles otorgados por Auth.
@Component
public class AuthServiceAuthenticationProvider implements AuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceAuthenticationProvider.class);

    private final AuthApiClient authApi;
    private final JwtPayloadParser parser;
    private final SesionUsuario sesion;
    private final Set<String> rolesHabilitados;

    public AuthServiceAuthenticationProvider(AuthApiClient authApi, JwtPayloadParser parser,
                                             SesionUsuario sesion, RolesProperties roles) {
        this.authApi = authApi;
        this.parser = parser;
        this.sesion = sesion;
        this.rolesHabilitados = Set.of(RolesProperties.ADMIN, RolesProperties.DONANTE,
                roles.rolEntidad().toUpperCase(Locale.ROOT));
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        Object credenciales = authentication.getCredentials();
        if (username == null || username.isBlank() || credenciales == null || credenciales.toString().isEmpty()) {
            throw new BadCredentialsException("Faltan credenciales");
        }

        TokenResponseDTO tokens = pedirTokens(username, credenciales.toString());

        TokenInfo info;
        try {
            info = parser.parsear(tokens.accessToken());
        } catch (IllegalArgumentException e) {
            log.error("El auth-service devolvió un token ilegible: {}", e.getMessage());
            throw new AuthenticationServiceException("Token inválido", e);
        }

        List<GrantedAuthority> authorities = info.roles().stream()
                .map(rol -> rol.toUpperCase(Locale.ROOT))
                .filter(rolesHabilitados::contains)
                .sorted(java.util.Comparator.comparingInt(rol -> RolesProperties.ADMIN.equals(rol) ? 0 : RolesProperties.DONANTE.equals(rol) ? 1 : 2))
                .limit(1)
                .<GrantedAuthority>map(rol -> new SimpleGrantedAuthority("ROLE_" + rol))
                .toList();
        if (authorities.isEmpty()) {
            throw new DisabledException("La cuenta no tiene un rol habilitado");
        }

        // Recién acá, con login y rol válidos, los tokens pasan a la sesión.
        sesion.iniciar(tokens.accessToken(), tokens.refreshToken(), info);
        return UsernamePasswordAuthenticationToken.authenticated(info.username(), null, authorities);
    }

    private TokenResponseDTO pedirTokens(String username, String password) {
        try {
            TokenResponseDTO tokens = authApi.login(username, password);
            if (tokens == null || tokens.accessToken() == null) {
                throw new AuthenticationServiceException("El auth-service no devolvió token");
            }
            return tokens;
        } catch (WebClientResponseException e) {
            int status = e.getStatusCode().value();
            if (status == 429) {
                throw new LockedException("Demasiados intentos", e);
            }
            if (status == 400 || status == 401) {
                throw new BadCredentialsException("Credenciales inválidas", e);
            }
            log.error("auth-service respondió {} al iniciar sesión", status);
            throw new AuthenticationServiceException("auth-service respondió " + status, e);
        } catch (AuthenticationException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("No se pudo contactar al auth-service: {}", e.getMessage());
            throw new AuthenticationServiceException("auth-service no disponible", e);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
