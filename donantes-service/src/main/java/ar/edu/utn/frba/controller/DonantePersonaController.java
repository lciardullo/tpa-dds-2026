package ar.edu.utn.frba.controller;


import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/donantes/personas")
public class DonantePersonaController {

    private final DonantePersonaService donantePersonaService;

    public DonantePersonaController(DonantePersonaService donantePersonaService) {
        this.donantePersonaService = donantePersonaService;
    }

    @GetMapping
    public List<DonantePersonaResponse> getAll() {
        return donantePersonaService.findAll();
    }

    @GetMapping({"/{id}"})
    public DonantePersonaResponse getById(@PathVariable Long id) {
        return donantePersonaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody DonantePersonaCreateRequest donante) {
        donantePersonaService.crearDonante(donante);
    }

    @PutMapping
    public DonantePersonaResponse update(@RequestBody DonantePersonaUpdateRequest request) {
        return donantePersonaService.update(request);
    }

    @PatchMapping("/{id}/medio-preferido")
    public DonantePersonaResponse actualizarMedioPreferido(@PathVariable Long id,
                                                           @RequestBody MedioContactoRequest request) {
        return donantePersonaService.actualizarMedioPreferido(id, request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        donantePersonaService.deleteById(id);
    }
}
