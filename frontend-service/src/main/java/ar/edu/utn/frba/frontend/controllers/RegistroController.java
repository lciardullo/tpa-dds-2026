package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import ar.edu.utn.frba.frontend.services.RegistroPublicoService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/registro")
public class RegistroController {
    private final RegistroPublicoService registro;

    public RegistroController(RegistroPublicoService registro) { this.registro = registro; }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("rubros", Intento.de("rubros", registro::rubros, List.of()));
        return "acceso/registro";
    }

    @PostMapping
    public String registrar(RegistroForm form, BindingResult binding, Model model) {
        try {
            if (binding.hasErrors()) throw new IllegalArgumentException("Revisá los campos con formato inválido.");
            registro.registrar(form);
            return "redirect:/login?registrado";
        } catch (RuntimeException e) {
            model.addAttribute("form", form.sinCredenciales());
            model.addAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de registro"));
            return formulario(model);
        }
    }
}
