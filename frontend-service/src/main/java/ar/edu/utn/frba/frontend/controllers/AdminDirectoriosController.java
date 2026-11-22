package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.DirectorioAdmin;
import ar.edu.utn.frba.frontend.dto.Pagina;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminDirectoriosController {
    private final DonantesApiService api;

    public AdminDirectoriosController(DonantesApiService api) {
        this.api = api;
    }

    @GetMapping("/admin/donantes")
    public String donantes(Model model, @RequestParam(defaultValue = "") String buscar,
                           @RequestParam(defaultValue = "0") int pagina) {
        mostrar(model, "donantes", buscar, pagina, DirectorioAdmin.Donante.class);
        return "admin/donantes";
    }

    @GetMapping("/admin/entidades")
    public String entidades(Model model, @RequestParam(defaultValue = "") String buscar,
                            @RequestParam(defaultValue = "0") int pagina) {
        mostrar(model, "entidades", buscar, pagina, DirectorioAdmin.Entidad.class);
        return "admin/entidades";
    }

    private <T> void mostrar(Model model, String recurso, String buscar, int pagina, Class<T> tipo) {
        try {
            api.directorio(recurso, buscar, pagina, tipo).mostrar(model, "filas");
        } catch (RuntimeException e) {
            Pagina.vacia(pagina).mostrar(model, "filas");
            model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
    }
}
