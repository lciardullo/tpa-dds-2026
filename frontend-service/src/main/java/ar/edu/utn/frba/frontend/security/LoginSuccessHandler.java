package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Tras el login cada rol va a su panel (/admin, /donante o /beneficiaria).
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final PanelPorRol panelPorRol;

    public LoginSuccessHandler(PanelPorRol panelPorRol) {
        this.panelPorRol = panelPorRol;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        request.getSession().setAttribute("avisoIngreso", "Iniciaste sesión correctamente.");
        var cache = new HttpSessionRequestCache();
        var guardada = cache.getRequest(request, response);
        cache.removeRequest(request, response);
        if (guardada != null && "GET".equals(guardada.getMethod())) {
            String ruta = java.net.URI.create(guardada.getRedirectUrl()).getPath();
            String contexto = request.getContextPath();
            if (ruta.startsWith(contexto) && ruta.substring(contexto.length()).matches("/rutas/[0-9]+/seguimiento|/donante/donaciones")) {
                response.sendRedirect(ruta);
                return;
            }
        }
        response.sendRedirect(request.getContextPath() + panelPorRol.destino(authentication));
    }
}
