package ar.edu.utn.frba.frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Vuelve al login con un código corto en la URL. El mensaje es el mismo para "usuario inexistente"
// y "contraseña incorrecta", para no revelar qué usuarios existen.
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        response.sendRedirect(request.getContextPath() + "/login?error=" + codigo(exception));
    }

    static String codigo(AuthenticationException e) {
        if (e instanceof BadCredentialsException) {
            return "credenciales";
        }
        if (e instanceof LockedException) {
            return "bloqueado";
        }
        if (e instanceof DisabledException) {
            return "sinrol";
        }
        return "servicio";
    }
}
