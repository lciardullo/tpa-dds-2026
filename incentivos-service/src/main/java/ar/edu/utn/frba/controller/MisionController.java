package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.service.mision.MisionService;

import java.util.List;

public class MisionController {

    private final MisionService misionService;

    public MisionController(
            MisionService misionService
    ) {
        this.misionService = misionService;
    }

    public List<MisionResponse>
    getMisionesByDonanteId(Long donanteId) {

        return misionService
                .findMisionesByDonanteId(donanteId);
    }
}