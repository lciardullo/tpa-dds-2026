package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/necesidades/extraordinarias")
public class NecesidadExtraordinariaController {

    private final NecesidadExtraordinariaService necesidadExtraordinariaService;

    public NecesidadExtraordinariaController(NecesidadExtraordinariaService necesidadExtraordinariaService) {
        this.necesidadExtraordinariaService = necesidadExtraordinariaService;
    }

    @GetMapping
    public List<NecesidadExtraordinariaResponse> getAll() {
        return necesidadExtraordinariaService.findAll();
    }

    @GetMapping({"/{id}"})
    public NecesidadExtraordinariaResponse getById(@PathVariable Long id) {
        return necesidadExtraordinariaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody NecesidadExtraordinariaCreateResponse necesidadExtraordinaria) {
        necesidadExtraordinariaService.crearNecesidadExtraordinaria(necesidadExtraordinaria);
    }

    @PutMapping
    public NecesidadExtraordinariaResponse update(@RequestBody NecesidadExtraordinariaUpdateRequest request) {
        return necesidadExtraordinariaService.update(request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        necesidadExtraordinariaService.deleteById(id);
    }
}
