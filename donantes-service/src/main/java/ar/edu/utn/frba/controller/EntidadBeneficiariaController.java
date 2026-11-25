package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.imp.BienvenidaEntidadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/entidades-beneficiarias")
public class EntidadBeneficiariaController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EntidadBeneficiariaController.class);
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final BienvenidaEntidadService bienvenida;

    public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService,
                                          BienvenidaEntidadService bienvenida) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.bienvenida = bienvenida;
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
    public EntidadBeneficiariaResponse create(@RequestBody EntidadBeneficiariaCreateRequest entidadBeneficiaria) {
        var creada = entidadBeneficiariaService.crearEntidad(entidadBeneficiaria);
        log.info("Entidad beneficiaria {} creada", creada.id());
        return creada;
    }

    @PostMapping("/{id}/bienvenida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void enviarBienvenida(@PathVariable Long id, @RequestBody BienvenidaRequest request) {
        bienvenida.notificar(id, request.email());
    }

    public record BienvenidaRequest(String email) {}

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "beneficiary.updated", value = "Entidad beneficiaria actualizada")
    public EntidadBeneficiariaResponse update(@RequestBody EntidadBeneficiariaUpdateRequest request) {
        return entidadBeneficiariaService.update(request);
    }

    @PostMapping("/{entidadId}/donaciones-segmentadas/{donacionSegmentadaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SERVICE') or hasAuthority('ASIGNAR_DONACIONES')")
    public EntidadBeneficiariaResponse asignarDonacion(@PathVariable Long entidadId,
                                                       @PathVariable Long donacionSegmentadaId,
                                                       @RequestParam(required = false) Long necesidadId) {
        var resultado = entidadBeneficiariaService.asignarDonacion(entidadId, donacionSegmentadaId, necesidadId);
        log.info("Segmento de donación {} asignado a la entidad {} para la necesidad {}",
                donacionSegmentadaId, entidadId, necesidadId);
        return resultado;
    }

    @DeleteMapping("/{entidadId}/necesidades/{necesidadId}")
    @PreAuthorize("hasRole('SERVICE')")
    @FlowLog(event = "beneficiary.need.removed", value = "Baja de necesidad de una entidad beneficiaria")
    public ResponseEntity<Void> eliminarNecesidad(@PathVariable Long entidadId, @PathVariable Long necesidadId) {
        return entidadBeneficiariaService.eliminarNecesidad(entidadId, necesidadId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping({"/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "beneficiary.deleted", value = "Entidad beneficiaria eliminada")
    public void delete(@PathVariable long id) {
        entidadBeneficiariaService.deleteById(id);
    }
}
