package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/entidades-beneficiarias")
public class EntidadBeneficiariaController {

    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @GetMapping
    public List<EntidadBeneficiariaResponse> getAll() {
        return entidadBeneficiariaService.findAll();
    }

    @GetMapping({"/{id}"})
    public EntidadBeneficiariaResponse getById(@PathVariable Long id) {
        return entidadBeneficiariaService.findById(id);
    }

    @GetMapping("/{id}/medio-contacto")
    public MedioContactoResponse getMediosContactoById(@PathVariable Long id) {
        return entidadBeneficiariaService.findMediosContactoById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody EntidadBeneficiariaCreateRequest entidadBeneficiaria) {
        entidadBeneficiariaService.crearEntidad(entidadBeneficiaria);
    }

    @PutMapping
    public EntidadBeneficiariaResponse update(@RequestBody EntidadBeneficiariaUpdateRequest request) {
        return entidadBeneficiariaService.update(request);
    }

    @PostMapping("/{entidadId}/donaciones-segmentadas/{donacionSegmentadaId}")
    public EntidadBeneficiariaResponse asignarDonacion(@PathVariable Long entidadId,
                                                       @PathVariable Long donacionSegmentadaId) {
        return entidadBeneficiariaService.asignarDonacion(entidadId, donacionSegmentadaId);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        entidadBeneficiariaService.deleteById(id);
    }
}
