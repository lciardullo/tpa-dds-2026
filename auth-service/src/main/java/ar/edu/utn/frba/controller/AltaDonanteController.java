package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.service.AltaDonanteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/donantes")
@PreAuthorize("hasRole('ADMIN')")
public class AltaDonanteController {
    private final AltaDonanteService altas;
    public AltaDonanteController(AltaDonanteService altas) { this.altas = altas; }

    @GetMapping("/disponibilidad")
    public Disponibilidad disponibilidad(@RequestParam String username) {
        return new Disponibilidad(altas.disponible(username));
    }

    @PostMapping
    @FlowLog(event = "account.donor.linked", value = "Perfil donante habilitado en la cuenta")
    public UsuarioController.UsuarioResponse crear(@RequestBody Solicitud solicitud) {
        return UsuarioController.UsuarioResponse.from(altas.crear(solicitud));
    }

    public record Disponibilidad(boolean disponible) {}

    @PostMapping("/validar-vinculo")
    public void validarVinculo(@RequestBody Solicitud solicitud) {
        altas.validarVinculo(solicitud.username(), solicitud.password(), "DONANTE");
    }

    @GetMapping("/importacion")
    public void validarImportacion(@RequestParam String username) { altas.validarImportacion(username); }

    @PostMapping("/importacion")
    @FlowLog(event = "account.donor.imported", value = "Cuenta de donante importada")
    public ImportacionRespuesta importar(@RequestBody Solicitud solicitud) {
        return new ImportacionRespuesta(altas.importar(solicitud));
    }

    public record ImportacionRespuesta(boolean credencialesGeneradas) {}
    // El rol no viene del cliente: este endpoint solo crea DONANTE.
    public record Solicitud(UUID solicitudId, String nombre, String username, String password) {
        @Override public String toString() { return "Solicitud[solicitudId=" + solicitudId + "]"; }
    }
}
