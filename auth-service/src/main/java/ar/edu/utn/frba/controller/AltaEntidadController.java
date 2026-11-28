package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.service.AltaDonanteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/entidades")
@PreAuthorize("hasRole('ADMIN')")
public class AltaEntidadController {
    private final AltaDonanteService altas;
    public AltaEntidadController(AltaDonanteService altas) { this.altas = altas; }

    @PostMapping("/validar-vinculo")
    public void validarVinculo(@RequestBody AltaDonanteController.Solicitud solicitud) {
        altas.validarVinculo(solicitud.username(), solicitud.password(), "ENTIDAD");
    }

    // El rol se fija en el servidor: el formulario no puede crear administradores.
    @PostMapping
    @FlowLog(event = "account.beneficiary.linked", value = "Perfil entidad habilitado en la cuenta")
    public UsuarioController.UsuarioResponse crear(@RequestBody AltaDonanteController.Solicitud solicitud) {
        return UsuarioController.UsuarioResponse.from(altas.crearEntidad(solicitud));
    }
}
