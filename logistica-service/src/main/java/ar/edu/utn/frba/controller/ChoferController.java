package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;
import ar.edu.utn.frba.service.choferService.Interface.ChoferService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/choferes")
public class ChoferController {

    private final ChoferService choferService;

    public ChoferController(ChoferService choferService) {
        this.choferService = choferService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<ChoferResponse> getAll() {
        return choferService.findAll();
    }

    @GetMapping("/pagina")
    @PreAuthorize("hasRole('ADMIN')")
    public ChoferService.PaginaChoferes pagina(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "") String buscar,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int pagina,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int tamanio) {
        return choferService.buscar(buscar, pagina, tamanio);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public ChoferResponse getById(@PathVariable Long id) {
        return choferService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "driver.created", value = "Chofer creado")
    public ChoferResponse create(@RequestBody ChoferCreateRequest request) {
        return choferService.create(request);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "driver.updated", value = "Chofer actualizado")
    public ChoferResponse update(@RequestBody ChoferUpdateRequest request) {
        return choferService.update(request);
    }

    @PatchMapping("/{id}/baja")
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "driver.deactivated", value = "Chofer dado de baja")
    public ChoferResponse darDeBaja(@PathVariable Long id) {
        return choferService.darDeBaja(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "driver.deleted", value = "Chofer eliminado")
    public void delete(@PathVariable Long id) {
        choferService.deleteById(id);
    }
}
