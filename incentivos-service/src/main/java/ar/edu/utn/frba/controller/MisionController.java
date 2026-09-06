package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.request.MisionCreateRequest;
import ar.edu.utn.frba.dto.response.MisionCatalogoResponse;
import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.service.mision.MisionCatalogoService;
import ar.edu.utn.frba.service.mision.MisionService;
import org.springframework.http.HttpStatus;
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
    public MisionCatalogoResponse crearMision(@RequestBody MisionCreateRequest request) {
        return misionCatalogoService.crearMision(request);
    }

    @GetMapping
    public List<MisionCatalogoResponse> getMisiones() {
        return misionCatalogoService.obtenerMisiones();
    }

    @GetMapping("/{donanteId}")
    public List<MisionResponse>
    getMisionesByDonanteId(
            @PathVariable UUID donanteId
    ) {

        return misionService
                .findMisionesByDonanteId(donanteId);
    }

    @PutMapping("/{donanteId}/completar/{idMision}")
    public MisionResponse completarMisionDeUnDonante(@PathVariable UUID donanteId, @PathVariable Long idMision){
        return misionService.completarMisionDeUnDonante(donanteId, idMision);
    }

}
