package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.EntregaPublicaDTO;
import ar.edu.utn.frba.frontend.services.LandingApiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final LandingApiService landingApi;

    public HomeController(LandingApiService landingApi) {
        this.landingApi = landingApi;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<EntregaPublicaDTO> entregas = landingApi.obtenerEntregasPublicas();
        model.addAttribute("stats", landingApi.obtenerEstadisticas(entregas));
        model.addAttribute("destacadas", landingApi.destacadas(entregas));
        model.addAttribute("entregasJson", landingApi.aJsonSeguro(entregas));
        return "home";
    }

    @GetMapping("/legal")
    public String legal() {
        return "legal";
    }
}
