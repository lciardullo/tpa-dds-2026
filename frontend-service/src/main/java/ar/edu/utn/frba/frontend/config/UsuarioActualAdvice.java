package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.services.UsuarioSimuladoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.LinkedHashMap;
import java.util.Map;

// Único lugar donde se simula el usuario logueado. Agrega "usuario" al Model de todas las vistas.
// Sin login todavía, el rol se deduce del prefijo de la URL (/admin, /donante, /beneficiaria)
// para poder ver los tres shells. El donante y la entidad se toman de datos reales (UsuarioSimuladoService).
// TODO: reemplazar por el usuario real de la sesión (Authentication) cuando esté el auth-service.
@ControllerAdvice
public class UsuarioActualAdvice {

    private final UsuarioSimuladoService simulado;

    public UsuarioActualAdvice(UsuarioSimuladoService simulado) {
        this.simulado = simulado;
    }

    @ModelAttribute("usuario")
    public UsuarioActualDTO usuario(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.equals("/admin") || path.startsWith("/admin/")) {
            Map<String, String> datos = new LinkedHashMap<>();
            datos.put("Email", "maria.paz@donatrack.org");
            datos.put("Sede", "Depósito Medrano");
            return new UsuarioActualDTO("María Paz", "MP", "ADMIN", "Administración", "/admin", datos, null, 0, null);
        }
        if (path.equals("/beneficiaria") || path.startsWith("/beneficiaria/")) {
            return simulado.beneficiaria();
        }
        if (path.equals("/donante") || path.startsWith("/donante/")) {
            return simulado.donante();
        }
        return null;   // páginas públicas y de acceso: no usan el shell
    }
}
