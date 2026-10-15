package ar.edu.utn.frba.frontend.services.imagenes;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import ar.edu.utn.frba.frontend.security.SesionUsuario;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class FotosEntregasService {
    private final LogisticaApiService logistica;
    private final UsuarioSesionService usuarios;
    private final ImagenesService imagenes;
    private final SesionUsuario sesion;
    public FotosEntregasService(LogisticaApiService logistica, UsuarioSesionService usuarios, ImagenesService imagenes, SesionUsuario sesion) {
        this.logistica = logistica; this.usuarios = usuarios; this.imagenes = imagenes; this.sesion = sesion;
    }
    public record Galeria(Long entregaId, List<String> fotos, boolean publicas) {}
    public Map<Long, Galeria> paraUsuario() {
        if (!sesion.autenticada()) return Map.of();
        var usuario = usuarios.actual(); if (usuario == null) return Map.of();
        Map<Long, Galeria> resultado = new HashMap<>();
        for (var e : logistica.obtenerEntregas()) {
            if (!"ENTREGADA".equals(e.estado()) || e.idDonacionSegmentada() == null) continue;
            boolean propia = "ADMIN".equals(usuario.rol()) || usuario.id() != null && lectores(e).contains(usuario.rol() + ":" + usuario.id());
            if (propia) resultado.put(e.idDonacionSegmentada(), new Galeria(e.id(), e.fotos() == null ? List.of() : e.fotos(), e.fotosPublicas()));
        }
        return resultado;
    }
    public void actualizarEntidad(Long id, List<MultipartFile> archivos, boolean publicas) {
        var usuario = usuarios.actual();
        if (!sesion.autenticada() || usuario == null || !"BENEFICIARIA".equals(usuario.rol()) || usuario.id() == null)
            throw new org.springframework.security.access.AccessDeniedException("Esta acción requiere una sesión de entidad beneficiaria.");
        var entrega = logistica.obtenerEntregas().stream().filter(e -> id.equals(e.id()) && "ENTREGADA".equals(e.estado())
                        && e.entidadBeneficiaria() != null && usuario.id().equals(String.valueOf(e.entidadBeneficiaria().id()))).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Elegí una entrega confirmada para cargar sus fotos."));
        var fotos = imagenes.guardarComprobantes(archivos, publicas, lectores(entrega));
        if (fotos.isEmpty()) throw new IllegalArgumentException("Elegí al menos una foto de la recepción.");
        logistica.actualizarFotosEntrega(id, fotos, publicas);
    }
    public static Set<String> lectores(EntregaDTO e) {
        var lectores = new HashSet<String>();
        if (e.entidadBeneficiaria() != null) lectores.add("BENEFICIARIA:" + e.entidadBeneficiaria().id());
        if (e.donacion() != null && e.donacion().donante() != null) lectores.add("DONANTE:" + e.donacion().donante().id());
        return lectores;
    }
}
