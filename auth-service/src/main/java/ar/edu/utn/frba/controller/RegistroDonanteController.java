package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.service.AltaDonanteService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/registro-donante")
public class RegistroDonanteController {
    private final AltaDonanteService altas;

    public RegistroDonanteController(AltaDonanteService altas) { this.altas = altas; }

    @PostMapping("/validar")
    public void validar(@RequestBody AltaDonanteController.Solicitud solicitud) {
        altas.validarRegistroPublico(solicitud);
    }

    @PostMapping
    @FlowLog(event = "account.donor.registered", value = "Registro de cuenta donante confirmado")
    public void registrar(@RequestBody AltaDonanteController.Solicitud solicitud) {
        altas.registrarPublico(solicitud);
    }
}
