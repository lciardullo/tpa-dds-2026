package ar.edu.utn.frba.controller;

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
    public MisionCatalogoResponse crearMision(@RequestBody MisionCreateRequest request) {
        return misionCatalogoService.crearMision(request);
    }

    @GetMapping
    @PreAuthorize(	"isAuthenticated()")
    public List<MisionCatalogoResponse> getMisiones() {
        return misionCatalogoService.obtenerMisiones();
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
    public MisionResponse completarMisionDeUnDonante(@PathVariable UUID donanteId, @PathVariable Long idMision){
        return misionService.completarMisionDeUnDonante(donanteId, idMision);
    }

}
