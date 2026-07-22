package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaExitosaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaFallidaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaNoRecibidaRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/v1/rutas")
public class RutaController {

    private final RutaService rutaService;

    public RutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @GetMapping
    public List<RutaResponse> getAllRutas() {
        return rutaService.findAllRutas();
    }

    @GetMapping("/{id}")
    public RutaResponse getRutaById(@PathVariable Long id) {
        return rutaService.findRutaById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RutaResponse createRuta(@RequestBody RutaCreateRequest request) {
        return rutaService.createRuta(request);
    }

    @PutMapping
    public RutaResponse updateRuta(@RequestBody RutaUpdateRequest request) {
        return rutaService.updateRuta(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRuta(@PathVariable Long id) {
        rutaService.deleteRutaById(id);
    }

    @PostMapping("/{id}/iniciar")
    public RutaResponse iniciarRuta(@PathVariable Long id) {
        return rutaService.iniciarRuta(id);
    }

    @PostMapping("/{id}/finalizar")
    public RutaResponse finalizarRuta(@PathVariable Long id) {
        return rutaService.finalizarRuta(id);
    }

    @PostMapping("/{rutaId}/entregas/{entregaId}/confirmar")
    public RutaResponse confirmarEntregaExitosa(@PathVariable Long rutaId,
                                                @PathVariable Long entregaId,
                                                @RequestBody(required = false) EntregaExitosaRequest request) {
        return rutaService.confirmarEntregaExitosa(rutaId, entregaId, request);
    }

    @PostMapping("/{rutaId}/entregas/{entregaId}/fallar")
    public RutaResponse registrarEntregaFallida(@PathVariable Long rutaId,
                                                @PathVariable Long entregaId,
                                                @RequestBody EntregaFallidaRequest request) {
        return rutaService.registrarEntregaFallida(rutaId, entregaId, request);
    }

    @PostMapping("/{rutaId}/entregas/{entregaId}/no-recibida")
    public RutaResponse marcarEntregaNoRecibida(@PathVariable Long rutaId,
                                                @PathVariable Long entregaId,
                                                @RequestBody EntregaNoRecibidaRequest request) {
        return rutaService.marcarEntregaNoRecibida(rutaId, entregaId, request);
    }

    @PostMapping("/{rutaId}/entregas/{entregaId}/volver-a-pendiente")
    public RutaResponse volverEntregaAPendiente(@PathVariable Long rutaId,
                                                @PathVariable Long entregaId) {
        return rutaService.volverEntregaAPendiente(rutaId, entregaId);
    }
}
