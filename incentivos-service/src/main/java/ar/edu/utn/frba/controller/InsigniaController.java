package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.service.insignia.Interface.InsigniaService;

import java.util.List;

public class InsigniaController {

    private final InsigniaService insigniaService;

    public InsigniaController(
            InsigniaService insigniaService
    ) {
        this.insigniaService = insigniaService;
    }

    public List<InsigniaResponse>
    getByDonanteId(Long donanteId) {

        return insigniaService
                .findByDonanteId(donanteId);
    }
}