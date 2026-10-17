package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.CambioPasswordForm;
import ar.edu.utn.frba.frontend.services.AuthApiClient;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
public class CambioPasswordController {
    private final AuthApiClient authApi;

    @GetMapping("/cambiar-password")
    public String formulario() {
        return "acceso/cambiar-password";
    }

    @PostMapping("/cambiar-password")
    public String cambiar(@ModelAttribute CambioPasswordForm form, Model model,
                          HttpServletRequest request, HttpServletResponse response, Authentication auth) {
        try {
            authApi.cambiarPassword(form);
            new SecurityContextLogoutHandler().logout(request, response, auth);
            return "redirect:/login?passwordActualizada";
        } catch (WebClientResponseException exception) {
            String mensaje = switch (exception.getStatusCode().value()) {
                case 401 -> "Correo o contraseña actual incorrectos.";
                case 429 -> "Hiciste demasiados intentos. Esperá unos minutos y probá de nuevo.";
                case 400 -> ErroresApi.mensajeGestion(exception, "el servicio de acceso");
                default -> "No pudimos comunicarnos con el servicio de acceso. Intentá nuevamente en unos minutos.";
            };
            model.addAttribute("error", mensaje);
        } catch (RuntimeException exception) {
            model.addAttribute("error", "No pudimos comunicarnos con el servicio de acceso. Intentá nuevamente en unos minutos.");
        }
        model.addAttribute("email", form.email());
        return "acceso/cambiar-password";
    }
}
