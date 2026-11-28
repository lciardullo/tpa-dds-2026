package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.security.PanelPorRol;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class AccesoController {

    private final PanelPorRol panelPorRol;

    public AccesoController(PanelPorRol panelPorRol) {
        this.panelPorRol = panelPorRol;
    }

    // El POST /login lo procesa Spring Security (SecurityConfig), que valida contra el auth-service.
    @GetMapping("/login")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:" + panelPorRol.destino(auth);   // ya tiene sesión: directo a su panel
        }
        return "acceso/login";
    }

    @GetMapping("/404")
    public String paginaNoEncontrada(Authentication auth, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("panel", panelPorRol.destino(auth));
        return "acceso/404";
    }

    // Destino del accessDeniedPage: el usuario está logueado pero su rol no alcanza para esa ruta.
    @GetMapping("/403")
    public String accesoDenegado(Authentication auth, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("panel", panelPorRol.destino(auth));
        return "acceso/403";
    }

}
