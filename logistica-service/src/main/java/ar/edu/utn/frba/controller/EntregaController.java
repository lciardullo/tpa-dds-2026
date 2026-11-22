package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.service.entregaService.Interface.EntregaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/entregas")
public class EntregaController {
    public record FotosRequest(List<String> fotos, boolean publicas) {}

    @org.springframework.web.bind.annotation.PatchMapping("/{id}/fotos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SERVICE')")
    @FlowLog(event = "delivery.photos.updated", value = "Fotos de entrega actualizadas")
    public void actualizarFotos(@PathVariable Long id, @RequestBody FotosRequest request) {
        entregaService.actualizarFotos(id, request.fotos(), request.publicas());
    }

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<EntregaResponse> getAll() {
        return entregaService.findAll();
    }

    @GetMapping("/por-segmentos")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<EntregaService.ResumenSegmento> porSegmentos(
            @org.springframework.web.bind.annotation.RequestParam List<Long> segmento) {
        return entregaService.porSegmentos(segmento);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public EntregaResponse getById(@PathVariable Long id) {
        return entregaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "delivery.created", value = "Entrega creada")
    public EntregaResponse create(@RequestBody EntregaRequest request) {
        return entregaService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "delivery.updated", value = "Entrega actualizada")
    public EntregaResponse update(@PathVariable Long id, @RequestBody EntregaRequest request) {
        return entregaService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "delivery.deleted", value = "Entrega eliminada")
    public void delete(@PathVariable Long id) {
        entregaService.deleteById(id);
    }
}
