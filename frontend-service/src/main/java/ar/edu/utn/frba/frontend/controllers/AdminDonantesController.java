package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import ar.edu.utn.frba.frontend.dto.RubroDTO;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.AltaDonanteAdminService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Alta de perfil y cuenta de acceso, autorizada por el administrador.
@Controller
@RequestMapping("/admin/donantes")
public class AdminDonantesController {

    private final DonantesApiService donantesApi;
    private final AltaDonanteAdminService registroService;

    public AdminDonantesController(DonantesApiService donantesApi, AltaDonanteAdminService registroService) {
        this.donantesApi = donantesApi;
        this.registroService = registroService;
    }

    @GetMapping("/registrar")
    public String registrar(Model model) {
        model.addAttribute("rubros", rubros());
        return "admin/donantes-registrar";
    }

    @PostMapping("/registrar")
    public String guardar(RegistroForm form, BindingResult binding, Model model, RedirectAttributes flash) {
        String error = null;
        if (binding.hasErrors()) {
            error = "Revisá los datos ingresados: hay campos con formato inválido.";
        } else {
            try {
                registroService.registrar(form);
            } catch (RuntimeException e) {
                error = ErroresApi.mensaje(e, "el servicio de donantes");
            }
        }
        if (error == null) {
            flash.addFlashAttribute("mensajeTitulo", "Donante registrado y acceso habilitado");
            flash.addFlashAttribute("mensaje", "Donante registrado y acceso habilitado. El usuario es su email; si ya tenía cuenta de entidad, conserva su contraseña y puede cambiar de perfil desde el menú.");
            return "redirect:/admin/donaciones/nueva";
        }
        model.addAttribute("form", form.sinCredenciales());
        model.addAttribute("error", error);
        model.addAttribute("errorTitulo", "No se pudo completar el registro");
        model.addAttribute("errorAyuda", "Conservamos los datos del formulario. Seguí la indicación del mensaje; si corresponde reintentar, volvé a ingresar la contraseña y su confirmación.");
        model.addAttribute("rubros", rubros());
        return "admin/donantes-registrar";
    }

    private List<RubroDTO> rubros() {
        return Intento.de("rubros", donantesApi::obtenerRubros, List.<RubroDTO>of());
    }
}
