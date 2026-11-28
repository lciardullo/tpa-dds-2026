package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/users")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "account.created", value = "Cuenta de usuario creada")
    public ResponseEntity<UsuarioResponse> crear(@RequestBody CrearUsuarioRequest request) {
        try {
            Usuario usuario = usuarioService.crearUsuario(
                    request.nombre(), request.username(), request.password(), request.roles());
            return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(usuario));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    public record CrearUsuarioRequest(String nombre, String username, String password, List<String> roles) { }

    public record UsuarioResponse(UUID id, String nombre, String username, List<String> roles) {
        static UsuarioResponse from(Usuario usuario) {
            return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getNombreDeUsuario(),
                    usuario.getRoles().stream().map(rol -> rol.getNombre()).toList());
        }
    }
}
