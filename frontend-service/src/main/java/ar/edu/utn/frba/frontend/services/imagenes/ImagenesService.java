package ar.edu.utn.frba.frontend.services.imagenes;

import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class ImagenesService {
    private final ImagenesStorage storage;
    private final UsuarioSesionService usuarios;
    public ImagenesService(ImagenesStorage storage, UsuarioSesionService usuarios) { this.storage = storage; this.usuarios = usuarios; }
    public String guardar(MultipartFile archivo, boolean publica, Set<String> lectores) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) throw new AccessDeniedException("Iniciá sesión para cargar fotos.");
        return storage.guardar(archivo, auth.getName(), publica, lectores).url();
    }
    public List<String> guardarComprobantes(List<MultipartFile> archivos, boolean publicas, Set<String> lectores) {
        var fotos = archivos == null ? List.<MultipartFile>of() : archivos.stream().filter(a -> !a.isEmpty()).toList();
        if (fotos.size() > 4) throw new IllegalArgumentException("Podés adjuntar hasta 4 fotos por recepción.");
        return fotos.stream().map(a -> guardar(a, publicas, lectores)).toList();
    }
    public ImagenesStorage.Imagen paraLectura(String nombre) {
        var imagen = storage.obtener(nombre);
        if (imagen.publica()) return imagen;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            if (imagen.propietario().equals(auth.getName()) || auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return imagen;
            var usuario = usuarios.actual();
            if (usuario != null && usuario.id() != null && imagen.lectores().contains(usuario.rol() + ":" + usuario.id())) return imagen;
        }
        throw new NoSuchElementException("Imagen inexistente");
    }
}
