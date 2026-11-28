package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/donantes/personas")
public class DonantePersonaController {

    private final DonantePersonaService donantePersonaService;

    public DonantePersonaController(DonantePersonaService donantePersonaService) {
        this.donantePersonaService = donantePersonaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<DonantePersonaResponse> getAll() {
        return donantePersonaService.findAll();
    }

    @GetMapping({"/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public DonantePersonaResponse getById(@PathVariable UUID id) {
        return donantePersonaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasRole('SERVICE') or hasAuthority('CREAR_DONANTES')")
    @FlowLog(event = "donor.created", value = "Donante persona física creado")
    public DonantePersonaResponse create(@RequestBody DonantePersonaCreateRequest donante) {
        return donantePersonaService.crearDonante(donante);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_DONANTES')")
    @FlowLog(event = "donor.updated", value = "Donante persona física actualizado")
    public DonantePersonaResponse update(@RequestBody DonantePersonaUpdateRequest request) {
        return donantePersonaService.update(request);
    }

    @PatchMapping("/{id}/mediopreferidos")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_DONANTES')")
    @FlowLog(event = "donor.contact.updated", value = "Medio de contacto del donante actualizado")
    public DonantePersonaResponse actualizarMedioPreferido(@PathVariable UUID id,
                                                           @RequestBody MedioContactoRequest request) {
        return donantePersonaService.actualizarMedioPreferido(id, request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ELIMINAR_DONANTES')")
    @FlowLog(event = "donor.deleted", value = "Donante persona física eliminado")
    public void delete(@PathVariable UUID id) {
        donantePersonaService.deleteById(id);
    }
}
