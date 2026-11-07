package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public List<EntidadBeneficiariaResponse> getAll() {
        return entidadBeneficiariaService.findAll();
    }

    @GetMapping({"/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public EntidadBeneficiariaResponse getById(@PathVariable Long id) {
        return entidadBeneficiariaService.findById(id);
    }

    @GetMapping("/{id}/medio-contacto")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public MedioContactoResponse getMediosContactoById(@PathVariable Long id) {
        return entidadBeneficiariaService.findMediosContactoById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public void create(@RequestBody EntidadBeneficiariaCreateRequest entidadBeneficiaria) {
        entidadBeneficiariaService.crearEntidad(entidadBeneficiaria);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public EntidadBeneficiariaResponse update(@RequestBody EntidadBeneficiariaUpdateRequest request) {
        return entidadBeneficiariaService.update(request);
    }

    @PostMapping("/{entidadId}/donaciones-segmentadas/{donacionSegmentadaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SERVICE') or hasAuthority('ASIGNAR_DONACIONES')")
    public EntidadBeneficiariaResponse asignarDonacion(@PathVariable Long entidadId,
                                                       @PathVariable Long donacionSegmentadaId,
                                                       @RequestParam(required = false) Long necesidadId) {
        return entidadBeneficiariaService.asignarDonacion(entidadId, donacionSegmentadaId, necesidadId);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable long id) {
        entidadBeneficiariaService.deleteById(id);
    }
}
