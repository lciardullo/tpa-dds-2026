package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.service.mision.MisionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/misiones")
public class MisionController {

    private final MisionService misionService;

    public MisionController(
            MisionService misionService
    ) {
        this.misionService = misionService;
    }

    @GetMapping("/{donanteId}")
    public List<MisionResponse>
    getMisionesByDonanteId(
            @PathVariable Long donanteId
    ) {

        return misionService
                .findMisionesByDonanteId(donanteId);
    }
}