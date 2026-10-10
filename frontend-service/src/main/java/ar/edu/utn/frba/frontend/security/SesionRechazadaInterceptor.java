package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// Corre después del controller y antes de renderizar la vista. Si TokenRelayFilter marcó que un
// servicio rechazó el token (o que la sesión venció), reemplaza la vista:
//  - 401: la sesión ya no sirve -> se cierra y se manda a /login?expirada.
//  - 403: el servicio no autoriza este rol para algo que el front ofrecía -> página 403.
// Se hace acá porque las excepciones de las llamadas se atrapan en los servicios y no llegan hasta aquí.
@Component
public class SesionRechazadaInterceptor implements HandlerInterceptor {

    private final PanelPorRol panelPorRol;

    public SesionRechazadaInterceptor(PanelPorRol panelPorRol) {
        this.panelPorRol = panelPorRol;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView mv) {
        Object rechazo = request.getAttribute(TokenRelayFilter.ATTR_RECHAZO);
        if (rechazo == null || mv == null) {
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        mv.clear();   // sin esto, el model de la vista original se agregaría como query params del redirect
        if (Integer.valueOf(403).equals(rechazo)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            mv.setViewName("acceso/403");
            mv.addObject("panel", panelPorRol.destino(auth));
            return;
        }
        new SecurityContextLogoutHandler().logout(request, response, auth);   // invalida la sesión y limpia el contexto
        mv.setViewName("redirect:/login?expirada");
    }
}
