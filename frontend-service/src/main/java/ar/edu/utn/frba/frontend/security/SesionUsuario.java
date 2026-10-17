package ar.edu.utn.frba.frontend.security;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.time.Duration;
import java.util.function.Function;

// Credenciales del usuario logueado. Es un bean de sesión: vive en la HttpSession del servidor,
// y al browser solo llega la cookie DONATRACK_FRONT_SID (un id opaco). Los tokens nunca se
// escriben en el Model, en las plantillas ni en cookies.
@Component
@SessionScope
public class SesionUsuario implements Serializable {

    // Par de tokens ya leído, listo para guardar (lo arma quien llama al refresh).
    public record Credenciales(String accessToken, String refreshToken, TokenInfo info) {
    }

    private String accessToken;
    private String refreshToken;
    private TokenInfo info;

    public synchronized void iniciar(String accessToken, String refreshToken, TokenInfo info) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.info = info;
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

    // Devuelve el access token, renovándolo antes si vence dentro de "margen". Es synchronized:
    // dos requests simultáneas de la misma sesión no pueden refrescar a la vez (el auth-service rota
    // el refresh token, así que el segundo intento con el refresh viejo fallaría y rompería la sesión).
    // Si la renovación falla se sigue con el token actual; si ya venció, vencida() lo informa.
    public synchronized String tokenVigente(Duration margen, Function<String, Credenciales> renovador) {
        if (accessToken == null) {
            return null;
        }
        if (info != null && refreshToken != null && info.venceEn(margen)) {
            try {
                Credenciales nuevas = renovador.apply(refreshToken);
                if (nuevas != null) {
                    iniciar(nuevas.accessToken(), nuevas.refreshToken(), nuevas.info());
                }
            } catch (RuntimeException e) {
                // refresh vencido, revocado o auth-service caído: se decide abajo según el vencimiento real
            }
        }
        return accessToken;
    }

    // true si hay sesión con token y éste ya venció (y no se pudo renovar).
    public synchronized boolean vencida() {
        return accessToken != null && info != null && info.venceEn(Duration.ZERO);
    }
}
