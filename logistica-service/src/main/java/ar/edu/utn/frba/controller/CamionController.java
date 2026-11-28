package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;
import ar.edu.utn.frba.service.camionService.Interface.CamionService;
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
@RequestMapping("/api/v1/camiones")
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES') or hasRole('SERVICE')")
    public List<CamionResponse> getAll() {
        return camionService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES') or hasRole('SERVICE')")
    public CamionResponse getById(@PathVariable Long id) {
        return camionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES')")
    @FlowLog(event = "truck.created", value = "Camión creado")
    public CamionResponse create(@RequestBody CamionCreateRequest request) {
        return camionService.create(request);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES')")
    @FlowLog(event = "truck.updated", value = "Camión actualizado")
    public CamionResponse update(@RequestBody CamionUpdateRequest request) {
        return camionService.update(request);
    }

    @PatchMapping("/{id}/baja")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES')")
    @FlowLog(event = "truck.deactivated", value = "Camión dado de baja")
    public CamionResponse darDeBaja(@PathVariable Long id) {
        return camionService.darDeBaja(id);
    }

    public record VinculoGpsRequest(String identificadorGps) { }

    @PutMapping("/{id}/gps")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES')")
    @FlowLog(event = "truck.gps.linked", value = "GPS vinculado al camión")
    public CamionResponse vincularGps(@PathVariable Long id, @RequestBody VinculoGpsRequest request) {
        return camionService.vincularGps(id, request.identificadorGps());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_CAMIONES')")
    @FlowLog(event = "truck.deleted", value = "Camión eliminado")
    public void delete(@PathVariable Long id) {
        camionService.deleteById(id);
    }
}
