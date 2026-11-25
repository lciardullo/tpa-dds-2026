package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AltaEntidadForm;
import ar.edu.utn.frba.frontend.services.AltaEntidadAdminService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/entidades")
public class AdminEntidadesController {
    private final AltaEntidadAdminService altas;
    public AdminEntidadesController(AltaEntidadAdminService altas) { this.altas = altas; }

    @GetMapping("/registrar")
    public String registrar() { return "admin/entidades-registrar"; }

    @PostMapping("/registrar")
    public String guardar(AltaEntidadForm form, BindingResult binding, Model model, RedirectAttributes flash) {
        String error = null;
        if (binding.hasErrors()) error = "Revisá los datos ingresados: hay campos con formato inválido.";
        else {
            try { altas.registrar(form); }
            catch (RuntimeException e) { error = ErroresApi.mensaje(e, "los servicios de registro"); }
        }
        if (error == null) {
            flash.addFlashAttribute("mensajeTitulo", "Entidad registrada y acceso habilitado");
            flash.addFlashAttribute("mensaje", "Programamos el correo de bienvenida. La entidad podrá iniciar sesión con su email. Si ya tenía cuenta donante, conserva su contraseña y puede cambiar de perfil desde el menú.");
            return "redirect:/admin/entidades/registrar";
        }
        model.addAttribute("form", form.sinCredenciales());
        model.addAttribute("error", error);
        model.addAttribute("errorTitulo", "No se pudo completar el registro");
        model.addAttribute("errorAyuda", "Conservamos los datos del formulario. Seguí la indicación del mensaje; si corresponde reintentar, volvé a ingresar la contraseña y su confirmación.");
        return "admin/entidades-registrar";
    }
}
