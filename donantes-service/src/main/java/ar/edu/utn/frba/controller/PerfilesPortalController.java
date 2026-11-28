package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.PerfilesPortalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/perfiles-portal")
@PreAuthorize("hasRole('SERVICE')")
public class PerfilesPortalController {
    private final PerfilesPortalService perfiles;

    public PerfilesPortalController(PerfilesPortalService perfiles) {
        this.perfiles = perfiles;
    }

    public record Consulta(String email) {}

    @PostMapping("/donante")
    public PerfilesPortalService.Perfil donante(@RequestBody Consulta consulta) {
        return perfiles.donante(consulta.email());
    }

    @PostMapping("/entidad")
    public PerfilesPortalService.Perfil entidad(@RequestBody Consulta consulta) {
        return perfiles.entidad(consulta.email());
    }
}
