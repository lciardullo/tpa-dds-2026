package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/v1")
public class RutaController {

    private final RutaService rutaService;

    public RutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @GetMapping("/camiones")
    public List<CamionResponse> getAllCamiones() {
        return rutaService.findAllCamiones();
    }

    @GetMapping("/camiones/{id}")
    public CamionResponse getCamionById(@PathVariable Long id) {
        return rutaService.findCamionById(id);
    }

    @PostMapping("/camiones")
    @ResponseStatus(HttpStatus.CREATED)
    public CamionResponse createCamion(@RequestBody CamionCreateRequest request) {
        return rutaService.createCamion(request);
    }

    @PutMapping("/camiones")
    public CamionResponse updateCamion(@RequestBody CamionUpdateRequest request) {
        return rutaService.updateCamion(request);
    }

    @PatchMapping("/camiones/{id}/baja")
    public CamionResponse darDeBajaCamion(@PathVariable Long id) {
        return rutaService.darDeBajaCamion(id);
    }

    @DeleteMapping("/camiones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCamion(@PathVariable Long id) {
        rutaService.deleteCamionById(id);
    }

    @GetMapping("/choferes")
    public List<ChoferResponse> getAllChoferes() {
        return rutaService.findAllChoferes();
    }

    @GetMapping("/choferes/{id}")
    public ChoferResponse getChoferById(@PathVariable Long id) {
        return rutaService.findChoferById(id);
    }

    @PostMapping("/choferes")
    @ResponseStatus(HttpStatus.CREATED)
    public ChoferResponse createChofer(@RequestBody ChoferCreateRequest request) {
        return rutaService.createChofer(request);
    }

    @PutMapping("/choferes")
    public ChoferResponse updateChofer(@RequestBody ChoferUpdateRequest request) {
        return rutaService.updateChofer(request);
    }

    @PatchMapping("/choferes/{id}/baja")
    public ChoferResponse darDeBajaChofer(@PathVariable Long id) {
        return rutaService.darDeBajaChofer(id);
    }

    @DeleteMapping("/choferes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChofer(@PathVariable Long id) {
        rutaService.deleteChoferById(id);
    }

    @GetMapping("/rutas")
    public List<RutaResponse> getAllRutas() {
        return rutaService.findAllRutas();
    }

    @GetMapping("/rutas/{id}")
    public RutaResponse getRutaById(@PathVariable Long id) {
        return rutaService.findRutaById(id);
    }

    @PostMapping("/rutas")
    @ResponseStatus(HttpStatus.CREATED)
    public RutaResponse createRuta(@RequestBody RutaCreateRequest request) {
        return rutaService.createRuta(request);
    }

    @PutMapping("/rutas")
    public RutaResponse updateRuta(@RequestBody RutaUpdateRequest request) {
        return rutaService.updateRuta(request);
    }

    @DeleteMapping("/rutas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRuta(@PathVariable Long id) {
        rutaService.deleteRutaById(id);
    }

    @PostMapping("/rutas/{id}/iniciar")
    public RutaResponse iniciarRuta(@PathVariable Long id) {
        return rutaService.iniciarRuta(id);
    }

    @PostMapping("/rutas/{id}/finalizar")
    public RutaResponse finalizarRuta(@PathVariable Long id) {
        return rutaService.finalizarRuta(id);
    }
}
