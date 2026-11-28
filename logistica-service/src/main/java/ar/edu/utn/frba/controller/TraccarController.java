package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.integration.traccar.PosicionTraccarRequest;
import ar.edu.utn.frba.service.monitoreo.imp.RecepcionTraccarService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/logistica/monitoreo/traccar")
public class TraccarController {
    private final RecepcionTraccarService recepcion;

    public TraccarController(RecepcionTraccarService recepcion) {
        this.recepcion = recepcion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SERVICE')")
    @ar.edu.utn.frba.observability.FlowLog(event = "tracking.position.received", value = "Posición GPS recibida de Traccar")
    public void recibir(@RequestBody PosicionTraccarRequest request) {
        recepcion.recibir(request);
    }
}
