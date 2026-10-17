package ar.edu.utn.frba.frontend.services.imagenes;

import ar.edu.utn.frba.frontend.security.SesionUsuario;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.multipart.MultipartFile;
import java.util.Set;
import java.util.Objects;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class FotoPerfilService {
    private final WebApiCallerService api;
    private final ImagenesService imagenes;
    private final SesionUsuario credenciales;
    private final String url;
    public FotoPerfilService(WebApiCallerService api, ImagenesService imagenes, SesionUsuario credenciales,
            @Value("${services.auth.base-url}") String url) { this.api = api; this.imagenes = imagenes; this.credenciales = credenciales; this.url = url + "/api/auth/perfil"; }
    public record Foto(String fotoUrl) {}
    public String actual(HttpSession sesion) {
        if (!credenciales.autenticada()) return null;
        Long momento = (Long) sesion.getAttribute("fotoPerfilMomento");
        String usuario = SecurityContextHolder.getContext().getAuthentication().getName();
        if (Objects.equals(usuario, sesion.getAttribute("fotoPerfilUsuario")) && momento != null && System.currentTimeMillis() - momento < 30_000) return (String) sesion.getAttribute("fotoPerfilUrl");
        try {
            Foto foto = api.get(url, Foto.class);
            String resultado = foto == null ? null : foto.fotoUrl();
            sesion.setAttribute("fotoPerfilUrl", resultado); sesion.setAttribute("fotoPerfilMomento", System.currentTimeMillis());
            sesion.setAttribute("fotoPerfilUsuario", usuario);
            return resultado;
        } catch (RuntimeException e) { return null; }
    }
    public void actualizar(MultipartFile foto, HttpSession sesion) {
        String nueva = imagenes.guardar(foto, true, Set.of());
        api.patch(url, new Foto(nueva), Void.class);
        sesion.setAttribute("fotoPerfilUrl", nueva); sesion.setAttribute("fotoPerfilMomento", System.currentTimeMillis());
        sesion.setAttribute("fotoPerfilUsuario", SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
