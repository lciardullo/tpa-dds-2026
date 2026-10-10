package ar.edu.utn.frba.frontend.security;

import org.springframework.stereotype.Component;

import java.util.Locale;

// Expone a las expresiones de las vistas el nombre del rol de entidad (que es configurable), para poder
// escribir sec:authorize="hasRole(@roles.entidad())" sin fijar el nombre en las plantillas.
@Component("roles")
public class RolesVistas {

    private final RolesProperties props;

    public RolesVistas(RolesProperties props) {
        this.props = props;
    }

    public String entidad() {
        return props.rolEntidad().toUpperCase(Locale.ROOT);
    }
}
