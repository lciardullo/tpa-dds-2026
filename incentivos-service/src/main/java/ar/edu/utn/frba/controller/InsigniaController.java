package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.insigniaService.Interface.InsigniaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/insignias")
public class InsigniaController {

    private final InsigniaService insigniaService;

    public InsigniaController(InsigniaService insigniaService) {
        this.insigniaService = insigniaService;
    }

    @GetMapping({"/{id}"})
    public List<InsiginiaResponse> getById(@PathVariable Long id) {
        return insigniaService.findById(id);
    }


}
