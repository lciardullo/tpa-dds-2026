package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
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

    @GetMapping({"/{idEntidad}"})
    public List<NecesidadRecurrenteResponse> getAll(@PathVariable Long idEntidad) {
        return necesidadRecurrenteService.findAll(idEntidad);
    }

    @GetMapping({"/{id}"})
    public NecesidadRecurrenteResponse getById(@PathVariable Long id) {
        return necesidadRecurrenteService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody EntidadBeneficiariaCreateRequest entidadBeneficiaria) {
        necesidadRecurrenteService.crearEntidad(entidadBeneficiaria);
    }

    @PutMapping
    public NecesidadRecurrenteResponse update(@RequestBody EntidadBeneficiariaUpdateRequest request) {
        return necesidadRecurrenteService.update(request);
    }

    @PostMapping("/{entidadId}/donaciones-segmentadas/{donacionSegmentadaId}")
    public NecesidadRecurrenteResponse asignarDonacion(@PathVariable Long entidadId,
                                                       @PathVariable Long donacionSegmentadaId) {
        return necesidadRecurrenteService.asignarDonacion(entidadId, donacionSegmentadaId);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        necesidadRecurrenteService.deleteById(id);
    }
}
