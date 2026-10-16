package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.security.PanelPorRol;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class SeguimientoController {
    private final PanelPorRol panel;

    public SeguimientoController(PanelPorRol panel) {
        this.panel = panel;
    }

    // El mapa del portal consulta únicamente las entregas autorizadas para la cuenta.
    @GetMapping("/rutas/{rutaId:\\d+}/seguimiento")
    public String mapa(Authentication authentication) {
        String destino = panel.destino(authentication);
        if (!java.util.Set.of("/admin", "/donante", "/beneficiaria").contains(destino)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return "redirect:" + destino + "/mapa";
    }
}
