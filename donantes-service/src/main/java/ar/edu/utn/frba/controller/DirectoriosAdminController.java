package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.DirectoriosAdminService;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/directorios")
@PreAuthorize("hasRole('ADMIN')")
public class DirectoriosAdminController {
    private final DirectoriosAdminService directorios;

    public DirectoriosAdminController(DirectoriosAdminService directorios) {
        this.directorios = directorios;
    }

    @GetMapping("/donantes")
    public Slice<DirectoriosAdminService.DonanteFila> donantes(@RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamanio) {
        return directorios.donantes(buscar, pagina, tamanio);
    }

    @GetMapping("/entidades")
    public Slice<DirectoriosAdminService.EntidadFila> entidades(@RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamanio) {
        return directorios.entidades(buscar, pagina, tamanio);
    }
}
