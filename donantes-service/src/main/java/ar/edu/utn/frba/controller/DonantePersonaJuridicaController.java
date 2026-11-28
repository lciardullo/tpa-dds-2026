package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaJuridicaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<DonantePersonaJuridicaResponse> getAll() {
        return donantePersonaJuridicaService.findAll();
    }

    @GetMapping({"/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public DonantePersonaJuridicaResponse getById(@PathVariable UUID id) {
        return donantePersonaJuridicaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasRole('SERVICE') or hasAuthority('CREAR_DONANTES')")
    @FlowLog(event = "donor.created", value = "Donante persona jurídica creado")
    public DonantePersonaJuridicaResponse create(@RequestBody DonantePersonaJuridicaCreateRequest donante) {
        return donantePersonaJuridicaService.crearDonante(donante);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_DONANTES')")
    @FlowLog(event = "donor.updated", value = "Donante persona jurídica actualizado")
    public DonantePersonaJuridicaResponse update(@RequestBody DonantePersonaJuridicaUpdateRequest request) {
        return donantePersonaJuridicaService.update(request);
    }

    @PatchMapping("/{id}/mediopreferidos")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_DONANTES')")
    @FlowLog(event = "donor.contact.updated", value = "Medio de contacto del donante actualizado")
    public DonantePersonaJuridicaResponse actualizarMedioPreferido(@PathVariable UUID id,
                                                                   @RequestBody MedioContactoRequest request) {
        return donantePersonaJuridicaService.actualizarMedioPreferido(id, request);
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ELIMINAR_DONANTES')")
    @FlowLog(event = "donor.deleted", value = "Donante persona jurídica eliminado")
    public void delete(@PathVariable UUID id) {
        donantePersonaJuridicaService.deleteById(id);
    }
}
