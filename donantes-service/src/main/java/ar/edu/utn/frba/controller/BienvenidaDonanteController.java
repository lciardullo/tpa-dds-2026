package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.service.donanteService.imp.BienvenidaDonanteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/donantes/bienvenida")
@PreAuthorize("hasRole('ADMIN')")
public class BienvenidaDonanteController {
    private final BienvenidaDonanteService bienvenida;
    public BienvenidaDonanteController(BienvenidaDonanteService bienvenida) { this.bienvenida = bienvenida; }
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @FlowLog(event = "donor.welcome.queued", value = "Aviso de bienvenida preparado para envío")
    public void enviar(@RequestBody BienvenidaDonanteService.Solicitud solicitud) {
        try { bienvenida.notificar(solicitud); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
