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
    private final ar.edu.utn.frba.frontend.services.imagenes.FotoPerfilService fotos;
    private final ar.edu.utn.frba.frontend.security.SeleccionRolService roles;

    public UsuarioActualAdvice(UsuarioSesionService usuarios, ar.edu.utn.frba.frontend.services.imagenes.FotoPerfilService fotos,
                              ar.edu.utn.frba.frontend.security.SeleccionRolService roles) {
        this.usuarios = usuarios;
        this.fotos = fotos;
        this.roles = roles;
    }

    @ModelAttribute
    public void avisoIngreso(HttpServletRequest request, org.springframework.ui.Model model) {
        var sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute("avisoIngreso") instanceof String mensaje) {
            if (!model.containsAttribute("mensaje")) model.addAttribute("mensaje", mensaje);
            sesion.removeAttribute("avisoIngreso");
        }
    }

    @ModelAttribute("rolesDisponibles")
    public java.util.List<ar.edu.utn.frba.frontend.security.SeleccionRolService.Opcion> rolesDisponibles(HttpServletRequest request) {
        String path = request.getRequestURI();
        return esRuta(path, "/admin") || esRuta(path, "/donante") || esRuta(path, "/beneficiaria") || esRuta(path, "/perfil")
                ? roles.opciones() : java.util.List.of();
    }

    @ModelAttribute("fotoPerfilUrl")
    public String fotoPerfil(HttpServletRequest request) {
        String path = request.getRequestURI();
        return esRuta(path, "/admin") || esRuta(path, "/donante") || esRuta(path, "/beneficiaria") || esRuta(path, "/perfil")
                ? fotos.actual(request.getSession()) : null;
    }

    @ModelAttribute("usuario")
    public UsuarioActualDTO usuario(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean pantallaInterna = esRuta(path, "/admin") || esRuta(path, "/donante") || esRuta(path, "/beneficiaria") || esRuta(path, "/perfil");
        return pantallaInterna ? usuarios.actual() : null;
    }

    private static boolean esRuta(String path, String prefijo) {
        return path.equals(prefijo) || path.startsWith(prefijo + "/");
    }
}
