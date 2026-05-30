package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/necesidades/recurrentes")
public class NecesidadRecurrenteController {

    private final NecesidadRecurrenteService necesidadRecurrenteService;

    public NecesidadRecurrenteController(NecesidadRecurrenteService necesidadRecurrenteService) {
        this.necesidadRecurrenteService = necesidadRecurrenteService;
    }

    @GetMapping
    public List<NecesidadRecurrenteResponse> getAll() {
        return necesidadRecurrenteService.findAll();
    }

    @GetMapping({"/{id}"})
    public NecesidadRecurrenteResponse getById(@PathVariable Long id) {
        return necesidadRecurrenteService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody NecesidadRecurrenteCreateResponse necesidadRecurrente) {
        necesidadRecurrenteService.crearNecesidadRecurrente(necesidadRecurrente);
    }

    @PutMapping
    public NecesidadRecurrenteResponse update(@RequestBody NecesidadRecurrenteUpdateRequest request) {
        return necesidadRecurrenteService.update(request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        necesidadRecurrenteService.deleteById(id);
    }
}
