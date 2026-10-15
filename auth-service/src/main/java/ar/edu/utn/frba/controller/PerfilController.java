package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.FotoPerfilService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth/perfil")
public class PerfilController {
    private final FotoPerfilService fotos;
    public PerfilController(FotoPerfilService fotos) { this.fotos = fotos; }
    public record FotoPerfil(String fotoUrl) {}
    @GetMapping public FotoPerfil obtener(Principal usuario) { return new FotoPerfil(fotos.obtener(usuario.getName())); }
    @PatchMapping @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizar(Principal usuario, @RequestBody FotoPerfil request) { fotos.actualizar(usuario.getName(), request.fotoUrl()); }
}
