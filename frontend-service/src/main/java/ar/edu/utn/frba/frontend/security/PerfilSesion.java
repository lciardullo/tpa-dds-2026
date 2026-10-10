package ar.edu.utn.frba.frontend.security;

import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;

// Perfil del usuario logueado ya armado (nombre, id de donante/entidad, insignia, notificaciones sin leer).
// Se guarda en la sesión para no consultar donantes-service en cada página; UsuarioSesionService decide
// cuándo está desactualizado.
@Component
@SessionScope
public class PerfilSesion implements Serializable {

    private UsuarioActualDTO perfil;
    private String username;
    private long momento;

    public synchronized UsuarioActualDTO vigente(String username, long vigenciaMs) {
        boolean sirve = perfil != null && username.equals(this.username)
                && System.currentTimeMillis() - momento < vigenciaMs;
        return sirve ? perfil : null;
    }

    public synchronized void guardar(String username, UsuarioActualDTO perfil) {
        this.username = username;
        this.perfil = perfil;
        this.momento = System.currentTimeMillis();
    }
}
