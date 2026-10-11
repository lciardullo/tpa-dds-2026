package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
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
        response.sendRedirect(request.getContextPath() + panelPorRol.destino(authentication));
    }
}
