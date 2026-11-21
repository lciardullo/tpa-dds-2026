package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dto.request.MisionCreateRequest;
import ar.edu.utn.frba.dto.response.MisionCatalogoResponse;
import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.service.mision.MisionCatalogoService;
import ar.edu.utn.frba.service.mision.MisionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/misiones")
public class MisionController {

    private final MisionService misionService;
    private final MisionCatalogoService misionCatalogoService;

    public MisionController(
            MisionService misionService,
            MisionCatalogoService misionCatalogoService
    ) {
        this.misionService = misionService;
        this.misionCatalogoService = misionCatalogoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN')")
    @FlowLog(event = "mission.created", value = "Misión creada")
    public MisionCatalogoResponse crearMision(@RequestBody MisionCreateRequest request) {
        return misionCatalogoService.crearMision(request);
    }

    @GetMapping
    @PreAuthorize(	"isAuthenticated()")
    public List<MisionCatalogoResponse> getMisiones() {
        return misionCatalogoService.obtenerMisiones();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "mission.deleted", value = "Misión eliminada")
    public void eliminar(@PathVariable Long id) { misionCatalogoService.eliminarMision(id); }

    public record ImagenRequest(String imagenBaseUrl) {}

    @PatchMapping("/{id}/imagen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "mission.image.updated", value = "Imagen de misión actualizada")
    public void imagen(@PathVariable Long id, @RequestBody ImagenRequest request) {
        misionCatalogoService.actualizarImagen(id, request.imagenBaseUrl());
    }

    @ExceptionHandler(ar.edu.utn.frba.exceptions.BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public java.util.Map<String, String> operacionInvalida(ar.edu.utn.frba.exceptions.BusinessException error) {
        return java.util.Map.of("mensaje", error.getMessage());
    }

    @GetMapping("/{donanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<MisionResponse>
    getMisionesByDonanteId(
            @PathVariable UUID donanteId
    ) {

        return misionService
                .findMisionesByDonanteId(donanteId);
    }

    @PutMapping("/{donanteId}/completar/{idMision}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "mission.completed", value = "Misión de donante completada")
    public MisionResponse completarMisionDeUnDonante(@PathVariable UUID donanteId, @PathVariable Long idMision){
        return misionService.completarMisionDeUnDonante(donanteId, idMision);
    }

}
