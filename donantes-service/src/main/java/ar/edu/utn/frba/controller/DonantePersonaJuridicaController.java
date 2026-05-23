package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaJuridicaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donantes/personas-juridicas")
public class DonantePersonaJuridicaController {

    private final DonantePersonaJuridicaService donantePersonaJuridicaService;

    public DonantePersonaJuridicaController(DonantePersonaJuridicaService donantePersonaJuridicaService) {
        this.donantePersonaJuridicaService = donantePersonaJuridicaService;
    }

    @GetMapping
    public List<DonantePersonaJuridicaResponse> getAll() {
        return donantePersonaJuridicaService.findAll();
    }

    @GetMapping({"/{id}"})
    public DonantePersonaJuridicaResponse getById(@PathVariable Long id) {
        return donantePersonaJuridicaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody DonantePersonaJuridicaCreateRequest donante) {
        donantePersonaJuridicaService.crearDonante(donante);
    }

    @PutMapping
    public DonantePersonaJuridicaResponse update(@RequestBody DonantePersonaJuridicaUpdateRequest request) {
        return donantePersonaJuridicaService.update(request);
    }

    @PatchMapping("/{id}/medio-preferido")
    public DonantePersonaJuridicaResponse actualizarMedioPreferido(@PathVariable Long id,
                                                                   @RequestBody MedioContactoRequest request) {
        return donantePersonaJuridicaService.actualizarMedioPreferido(id, request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        donantePersonaJuridicaService.deleteById(id);
    }
}
