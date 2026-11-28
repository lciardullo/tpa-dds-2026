package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.service.insignia.Interface.InsigniaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/insignias")
public class InsigniaController {

    private final InsigniaService insigniaService;
    private final ar.edu.utn.frba.service.insignia.ImagenInsigniaService imagenes;

    public InsigniaController(
            InsigniaService insigniaService, ar.edu.utn.frba.service.insignia.ImagenInsigniaService imagenes
    ) {
        this.insigniaService = insigniaService;
        this.imagenes = imagenes;
    }

    public record ImagenRequest(String imagenBaseUrl) {}
    @GetMapping @PreAuthorize("hasRole('ADMIN')")
    public List<InsigniaResponse> catalogo() { return imagenes.catalogo(); }
    @PatchMapping("/{id}/imagen") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "badge.image.updated", value = "Imagen de insignia actualizada")
    public void imagen(@PathVariable Long id, @RequestBody ImagenRequest request) { imagenes.actualizar(id, request.imagenBaseUrl()); }

    @GetMapping("/{donanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<InsigniaResponse>
    getByDonanteId(
            @PathVariable UUID donanteId
    ) {

        return insigniaService
                .findByDonanteId(donanteId);
    }
}
