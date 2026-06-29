package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest;
import ar.edu.utn.frba.dtos.monitoreo.UbicacionCamionResponse;
import ar.edu.utn.frba.service.monitoreo.Interface.MonitoreoCamionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logistica/monitoreo")
public class MonitoreoCamionController {

    private final MonitoreoCamionService monitoreoCamionService;

    public MonitoreoCamionController(MonitoreoCamionService monitoreoCamionService) {
        this.monitoreoCamionService = monitoreoCamionService;
    }

    @PostMapping("/ubicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public UbicacionCamionResponse registrarUbicacion(@RequestBody ReporteUbicacionRequest request) {
        return monitoreoCamionService.registrarUbicacion(request);
    }

    @GetMapping("/ubicaciones/ultimas")
    public List<UbicacionCamionResponse> obtenerUltimasUbicaciones() {
        return monitoreoCamionService.obtenerUltimasUbicaciones();
    }

    @GetMapping("/camiones/{camionId}/ubicacion-actual")
    public UbicacionCamionResponse obtenerUltimaUbicacionDeCamion(@PathVariable Long camionId) {
        return monitoreoCamionService.obtenerUltimaUbicacionDeCamion(camionId);
    }
}
