package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.imagenes.FotoPerfilService;
import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

@Controller
public class FotoPerfilController {
    private final FotoPerfilService fotos;
    private final UsuarioSesionService usuarios;
    public FotoPerfilController(FotoPerfilService fotos, UsuarioSesionService usuarios) { this.fotos = fotos; this.usuarios = usuarios; }
    @PostMapping("/perfil/foto")
    public String guardar(@RequestParam MultipartFile foto, HttpSession sesion, RedirectAttributes flash) {
        var usuario = usuarios.actual();
        try { fotos.actualizar(foto, sesion); flash.addFlashAttribute("mensaje", "Foto de perfil guardada."); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de acceso")); }
        return "redirect:" + (usuario == null ? "/login" : usuario.rutaBase());
    }
}
