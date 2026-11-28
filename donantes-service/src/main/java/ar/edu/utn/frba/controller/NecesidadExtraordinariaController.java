package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public List<NecesidadExtraordinariaResponse> getAll() {
        return necesidadExtraordinariaService.findAll();
    }

    @GetMapping({"/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public NecesidadExtraordinariaResponse getById(@PathVariable Long id) {
        return necesidadExtraordinariaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CREAR_NECESIDADES') or hasRole('SERVICE')")
    @FlowLog(event = "need.extraordinary.created", value = "Necesidad extraordinaria creada")
    public void create(@RequestBody NecesidadExtraordinariaCreateRequest necesidadExtraordinaria) {
        necesidadExtraordinariaService.crearNecesidadExtraordinaria(necesidadExtraordinaria);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('EDITAR_NECESIDADES')")
    @FlowLog(event = "need.extraordinary.updated", value = "Necesidad extraordinaria actualizada")
    public NecesidadExtraordinariaResponse update(@RequestBody NecesidadExtraordinariaUpdateRequest request) {
        return necesidadExtraordinariaService.update(request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ELIMINAR_NECESIDADES')")
    @FlowLog(event = "need.extraordinary.deleted", value = "Necesidad extraordinaria eliminada")
    public void delete(@PathVariable long id) {
        necesidadExtraordinariaService.deleteById(id);
    }
}
