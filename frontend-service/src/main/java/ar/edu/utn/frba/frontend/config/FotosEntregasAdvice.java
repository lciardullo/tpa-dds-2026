package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@ControllerAdvice
public class FotosEntregasAdvice {
    private final FotosEntregasService fotos;
    public FotosEntregasAdvice(FotosEntregasService fotos) { this.fotos = fotos; }
    @ModelAttribute("fotosEntregas")
    public Map<Long, FotosEntregasService.Galeria> fotos(HttpServletRequest request) {
        if (!Set.of("/admin/donaciones", "/donante/donaciones", "/beneficiaria/donaciones").contains(request.getRequestURI())) return Map.of();
        try { return fotos.paraUsuario(); } catch (RuntimeException e) { return Map.of(); }
    }
}
