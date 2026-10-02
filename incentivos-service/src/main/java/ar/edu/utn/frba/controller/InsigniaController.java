package ar.edu.utn.frba.controller;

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

    public InsigniaController(
            InsigniaService insigniaService
    ) {
        this.insigniaService = insigniaService;
    }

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
