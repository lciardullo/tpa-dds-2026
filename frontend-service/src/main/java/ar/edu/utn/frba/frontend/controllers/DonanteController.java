package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.DonantesApiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donantes")
public class DonanteController {

    private final DonantesApiService donantesApiService;

    public DonanteController(DonantesApiService donantesApiService) {
        this.donantesApiService = donantesApiService;
    }

    @GetMapping
    public String listar(Model model,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int paginaPersonas,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int paginaJuridicas) {
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(donantesApiService.obtenerPersonas(), paginaPersonas)
                .mostrar(model, "personas", "paginacionPersonas");
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(donantesApiService.obtenerPersonasJuridicas(), paginaJuridicas)
                .mostrar(model, "personasJuridicas", "paginacionJuridicas");
        return "donantes/lista";
    }
}
