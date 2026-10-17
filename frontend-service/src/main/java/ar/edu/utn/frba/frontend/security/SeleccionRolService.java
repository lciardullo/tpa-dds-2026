package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;

/** Mantiene un único rol activo, elegido entre los roles otorgados por Auth. */
@Service
public class SeleccionRolService {
    private final SesionUsuario sesion;
    private final RolesProperties roles;
    private final PanelPorRol panel;

    public SeleccionRolService(SesionUsuario sesion, RolesProperties roles, PanelPorRol panel) {
        this.sesion = sesion; this.roles = roles; this.panel = panel;
    }

    public record Opcion(String valor, String etiqueta, boolean activo) {}

    public List<Opcion> opciones() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var info = sesion.info();
        if (!sesion.autenticada() || info == null || auth == null || !auth.isAuthenticated()
                || !info.username().equals(auth.getName())) return List.of();
        return List.of(RolesProperties.ADMIN, RolesProperties.DONANTE, roles.rolEntidad().toUpperCase(Locale.ROOT)).stream()
                .filter(rol -> info.roles().stream().anyMatch(rol::equalsIgnoreCase))
                .map(rol -> new Opcion(rol, etiqueta(rol), auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_" + rol))))
                .toList();
    }

    public String seleccionar(String rol, HttpServletRequest request, HttpServletResponse response) {
        Opcion opcion = opciones().stream().filter(o -> o.valor().equals(rol)).findFirst()
                .orElseThrow(() -> new AccessDeniedException("Tu cuenta no tiene ese rol asignado."));
        var anterior = SecurityContextHolder.getContext().getAuthentication();
        var auth = UsernamePasswordAuthenticationToken.authenticated(anterior.getPrincipal(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + opcion.valor())));
        var contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);
        new HttpSessionSecurityContextRepository().saveContext(contexto, request, response);
        return panel.destino(auth);
    }

    private String etiqueta(String rol) {
        if (RolesProperties.ADMIN.equals(rol)) return "Administración";
        return RolesProperties.DONANTE.equals(rol) ? "Donante" : "Entidad beneficiaria";
    }
}
