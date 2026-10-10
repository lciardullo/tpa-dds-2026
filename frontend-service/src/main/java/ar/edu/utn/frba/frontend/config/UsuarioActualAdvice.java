package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Agrega "usuario" al Model de las pantallas internas (sidebar y topbar del shell) con el usuario REAL
// de la sesión. Las páginas públicas y de acceso no usan el shell, así que ahí no se arma (evita
// consultar donantes-service en la landing). Qué se puede ver lo decide SecurityConfig, no esta clase.
@ControllerAdvice
public class UsuarioActualAdvice {

    private final UsuarioSesionService usuarios;

    public UsuarioActualAdvice(UsuarioSesionService usuarios) {
        this.usuarios = usuarios;
    }

    @ModelAttribute("usuario")
    public UsuarioActualDTO usuario(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean pantallaInterna = esRuta(path, "/admin") || esRuta(path, "/donante") || esRuta(path, "/beneficiaria");
        return pantallaInterna ? usuarios.actual() : null;
    }

    private static boolean esRuta(String path, String prefijo) {
        return path.equals(prefijo) || path.startsWith(prefijo + "/");
    }
}
