package ar.edu.utn.frba.frontend.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

// Decide a qué panel va cada rol. Se usa tras el login, en /login si ya hay sesión y en la página 403.
@Component
public class PanelPorRol {

    private final RolesProperties roles;

    public PanelPorRol(RolesProperties roles) {
        this.roles = roles;
    }

    public String destino(Authentication auth) {
        if (auth == null) {
            return "/";
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String rol = authority.getAuthority();
            if (rol.equals("ROLE_" + RolesProperties.ADMIN)) {
                return "/admin";
            }
            if (rol.equals("ROLE_" + RolesProperties.DONANTE)) {
                return "/donante";
            }
            if (rol.equals("ROLE_" + roles.rolEntidad().toUpperCase())) {
                return "/beneficiaria";
            }
        }
        return "/";
    }
}
