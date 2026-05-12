package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.service.donanteService.Interface.DonanteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/donantes")
public class DonanteController {

    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @GetMapping
    public List<Donante> getAll() {
        return donanteService.listarDonantes();
    }

    @GetMapping({"/{id}"})
    public Donante getById(@PathVariable String id) {
        return donanteService.obtenerDonante(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody Donante donante) {
        donanteService.registrarDonante(donante);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        donanteService.eliminarDonante(id);
    }
}
