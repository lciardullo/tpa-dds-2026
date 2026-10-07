package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import ar.edu.utn.frba.frontend.dto.RubroDTO;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.RegistroService;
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

// Alta de donantes hecha por el admin en el depósito (sin contraseña: el donante no tiene cuenta todavía).
@Controller
@RequestMapping("/admin/donantes")
public class AdminDonantesController {

    private final DonantesApiService donantesApi;
    private final RegistroService registroService;

    public AdminDonantesController(DonantesApiService donantesApi, RegistroService registroService) {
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
                registroService.registrarDonante(form);
            } catch (RuntimeException e) {
                error = ErroresApi.mensaje(e, "el servicio de donantes");
            }
        }
        if (error == null) {
            flash.addFlashAttribute("mensaje", "Donante registrado correctamente.");
            return "redirect:/admin/donaciones/nueva";
        }
        model.addAttribute("form", form);
        model.addAttribute("error", error);
        model.addAttribute("rubros", rubros());
        return "admin/donantes-registrar";
    }

    private List<RubroDTO> rubros() {
        return Intento.de("rubros", donantesApi::obtenerRubros, List.<RubroDTO>of());
    }
}
