package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.security.SeleccionRolService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SeleccionRolController {
    private final SeleccionRolService seleccion;
    public SeleccionRolController(SeleccionRolService seleccion) { this.seleccion = seleccion; }

    @PostMapping("/perfil/rol")
    public String seleccionar(@RequestParam String rol, HttpServletRequest request, HttpServletResponse response, org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        String destino = seleccion.seleccionar(rol, request, response);
        flash.addFlashAttribute("mensaje", "Cambiaste de perfil correctamente.");
        return "redirect:" + destino;
    }
}
