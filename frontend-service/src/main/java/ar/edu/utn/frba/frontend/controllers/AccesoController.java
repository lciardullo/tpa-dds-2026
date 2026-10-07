package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import ar.edu.utn.frba.frontend.dto.RubroDTO;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.RegistroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Controller
public class AccesoController {

    private static final Logger log = LoggerFactory.getLogger(AccesoController.class);

    private final DonantesApiService donantesApi;
    private final RegistroService registroService;

    public AccesoController(DonantesApiService donantesApi, RegistroService registroService) {
        this.donantesApi = donantesApi;
        this.registroService = registroService;
    }

    @GetMapping("/login")
    public String login() {
        return "acceso/login";
    }

    // TODO: login real con el auth-service (sesión + JWT guardado en la sesión del front). Hasta entonces
    //  no se validan credenciales y se entra al panel de donante para poder recorrer el flujo.
    @PostMapping("/login")
    public String iniciarSesion() {
        return "redirect:/donante";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("rubros", rubros());
        return "acceso/registro";
    }

    @PostMapping("/registro")
    public String registrar(RegistroForm form, BindingResult binding, Model model) {
        String error = null;
        if (binding.hasErrors()) {
            error = "Revisá los datos ingresados: hay campos con formato inválido.";
        } else {
            try {
                registroService.registrar(form);
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            } catch (WebClientResponseException e) {
                log.warn("donantes-service rechazó el registro: {}", e.getStatusCode());
                error = "El servicio rechazó los datos (" + e.getStatusCode().value() + "). Revisalos e intentá de nuevo.";
            } catch (RuntimeException e) {
                log.warn("No se pudo registrar: {}", e.getMessage());
                error = "No pudimos comunicarnos con el servicio de donantes. Intentá nuevamente en unos minutos.";
            }
        }

        if (error == null) {
            return "redirect:/login?registrado";
        }
        model.addAttribute("form", form);
        model.addAttribute("error", error);
        model.addAttribute("rubros", rubros());
        return "acceso/registro";
    }

    // Si donantes-service no responde, el select de rubro queda vacío y el resto del formulario sigue andando.
    private List<RubroDTO> rubros() {
        try {
            return donantesApi.obtenerRubros();
        } catch (RuntimeException e) {
            log.warn("No se pudieron obtener los rubros: {}", e.getMessage());
            return List.of();
        }
    }
}
