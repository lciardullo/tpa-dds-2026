package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.services.AuthApiClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

// Al cerrar sesión se revoca el refresh token en el auth-service (para que no pueda reutilizarse)
// y se borran los tokens de la sesión. Si el auth-service no responde, el logout local igual se completa.
// Corre antes de que Spring invalide la HttpSession, por eso primero mira si la sesión existe:
// tocar el bean de sesión sin sesión crearía una nueva.
@Component
public class AuthServiceLogoutHandler implements LogoutHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceLogoutHandler.class);

    private final AuthApiClient authApi;
    private final SesionUsuario sesion;

    public AuthServiceLogoutHandler(AuthApiClient authApi, SesionUsuario sesion) {
        this.authApi = authApi;
        this.sesion = sesion;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (request.getSession(false) == null) {
            return;
        }
        String refreshToken = sesion.refreshToken();
        if (refreshToken != null) {
            try {
                authApi.logout(refreshToken);
            } catch (RuntimeException e) {
                log.error("No se pudo revocar el refresh token en el auth-service: {}", e.getMessage());
            }
        }
        sesion.limpiar();
    }
}
