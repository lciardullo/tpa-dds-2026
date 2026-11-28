package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public List<NecesidadRecurrenteResponse> getAll() {
        return necesidadRecurrenteService.findAll();
    }

    @GetMapping({"/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public NecesidadRecurrenteResponse getById(@PathVariable Long id) {
        return necesidadRecurrenteService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CREAR_NECESIDADES') or hasRole('SERVICE')")
    @FlowLog(event = "need.recurring.created", value = "Necesidad recurrente creada")
    public void create(@RequestBody NecesidadRecurrenteCreateRequest necesidadRecurrente) {
        necesidadRecurrenteService.crearNecesidadRecurrente(necesidadRecurrente);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('EDITAR_NECESIDADES')")
    @FlowLog(event = "need.recurring.updated", value = "Necesidad recurrente actualizada")
    public NecesidadRecurrenteResponse update(@RequestBody NecesidadRecurrenteUpdateRequest request) {
        return necesidadRecurrenteService.update(request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ELIMINAR_NECESIDADES')")
    @FlowLog(event = "need.recurring.deleted", value = "Necesidad recurrente eliminada")
    public void delete(@PathVariable long id) {
        necesidadRecurrenteService.deleteById(id);
    }
}
