package ar.edu.utn.frba.frontend.security;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;

// Credenciales del usuario logueado. Es un bean de sesión: vive en la HttpSession del servidor,
// y al browser solo llega la cookie DONATRACK_FRONT_SID (un id opaco). Los tokens nunca se
// escriben en el Model, en las plantillas ni en cookies.
@Component
@SessionScope
public class SesionUsuario implements Serializable {

    private String accessToken;
    private String refreshToken;
    private TokenInfo info;

    public synchronized void iniciar(String accessToken, String refreshToken, TokenInfo info) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.info = info;
    }

    // Tras un refresh el auth-service entrega un par nuevo (rota el refresh token).
    public synchronized void actualizarTokens(String accessToken, String refreshToken, TokenInfo info) {
        iniciar(accessToken, refreshToken, info);
    }

    public synchronized void limpiar() {
        accessToken = null;
        refreshToken = null;
        info = null;
    }

    public synchronized boolean autenticada() {
        return accessToken != null;
    }

    public synchronized String accessToken() {
        return accessToken;
    }

    public synchronized String refreshToken() {
        return refreshToken;
    }

    public synchronized TokenInfo info() {
        return info;
    }
}