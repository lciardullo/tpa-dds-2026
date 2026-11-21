package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Distingue los dos motivos de un 403:
//  - Falta o no coincide el token CSRF: casi siempre es un formulario que quedó abierto y la sesión venció
//    (o hay dos pestañas con sesiones distintas). No es un tema de permisos, y mostrar "no tenés permiso"
//    confundiría. Sin sesión -> al login; con sesión -> página 403 con el aviso de formulario vencido.
//  - Rol insuficiente: oculta las páginas de administración con un 404.
@Component
public class AccesoDenegadoHandler implements AccessDeniedHandler {

    private final AccessDeniedHandlerImpl porRol = new AccessDeniedHandlerImpl();
    private final PanelPorRol panelPorRol;

    public AccesoDenegadoHandler(PanelPorRol panelPorRol) {
        this.panelPorRol = panelPorRol;
        porRol.setErrorPage("/403");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException, ServletException {
        if (exception instanceof CsrfException) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean logueado = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
            // Un login viejo puede reenviarse tras autenticar otra pestaña o hacer doble clic.
            // Ya hay sesión: no se procesan las credenciales reenviadas ni se cambia de cuenta.
            if (logueado && "POST".equals(request.getMethod())
                    && (request.getContextPath() + "/login").equals(request.getRequestURI())) {
                response.sendRedirect(request.getContextPath() + panelPorRol.destino(auth));
                return;
            }
            response.sendRedirect(request.getContextPath() + (logueado ? "/403?csrf" : "/login?expirada"));
            return;
        }
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        boolean paginaAdministracion = ruta.equals("/admin") || ruta.startsWith("/admin/")
                || ruta.equals("/donantes") || ruta.startsWith("/donantes/");
        if (paginaAdministracion && ("GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod()))) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.getRequestDispatcher("/404").forward(request, response);
            return;
        }
        porRol.handle(request, response, exception);
    }
}
