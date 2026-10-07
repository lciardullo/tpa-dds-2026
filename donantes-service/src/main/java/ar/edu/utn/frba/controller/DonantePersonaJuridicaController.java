package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaJuridicaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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
    public DonantePersonaJuridicaResponse getById(@PathVariable UUID id) {
        return donantePersonaJuridicaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonantePersonaJuridicaResponse create(@RequestBody DonantePersonaJuridicaCreateRequest donante) {
        return donantePersonaJuridicaService.crearDonante(donante);
    }

    @PutMapping
    public DonantePersonaJuridicaResponse update(@RequestBody DonantePersonaJuridicaUpdateRequest request) {
        return donantePersonaJuridicaService.update(request);
    }

    @PatchMapping("/{id}/mediopreferidos")
    public DonantePersonaJuridicaResponse actualizarMedioPreferido(@PathVariable UUID id,
                                                                   @RequestBody MedioContactoRequest request) {
        return donantePersonaJuridicaService.actualizarMedioPreferido(id, request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        donantePersonaJuridicaService.deleteById(id);
    }
}
