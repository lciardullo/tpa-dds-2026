package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.MetricasDTO;
import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.security.PerfilSesion;
import ar.edu.utn.frba.frontend.security.RolesProperties;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

// Quién es el usuario logueado, a partir de la sesión.
//
// El rol y el username salen del JWT del auth-service. El JWT NO trae el id del donante ni de la entidad,
// así que el vínculo se hace por el username: el username de la cuenta tiene que ser el email de contacto
// del donante o de la entidad en donantes-service (comparación sin distinguir mayúsculas).
// Si no hay coincidencia el usuario entra igual, pero sin id: sus listas salen vacías y se avisa en el menú.
// TODO: si el equipo agrega el claim donanteId/entidadId al JWT, reemplazar la búsqueda por ese dato.
@Service
public class UsuarioSesionService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioSesionService.class);
    private static final long VIGENCIA_MS = 30_000;

    private final DonantesApiService donantes;
    private final IncentivosApiService incentivos;
    private final NotificacionesVistaService notificaciones;
    private final PerfilSesion perfilSesion;
    private final RolesProperties roles;

    public UsuarioSesionService(DonantesApiService donantes, IncentivosApiService incentivos,
                                NotificacionesVistaService notificaciones, PerfilSesion perfilSesion,
                                RolesProperties roles) {
        this.donantes = donantes;
        this.incentivos = incentivos;
        this.notificaciones = notificaciones;
        this.perfilSesion = perfilSesion;
        this.roles = roles;
    }

    // null si no hay un usuario logueado.
    public UsuarioActualDTO actual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        String username = auth.getName();
        String clavePerfil = username + ":" + auth.getAuthorities().stream().map(a -> a.getAuthority()).sorted().toList();
        UsuarioActualDTO enSesion = perfilSesion.vigente(clavePerfil, VIGENCIA_MS);
        if (enSesion != null) {
            return enSesion;
        }
        UsuarioActualDTO armado = armar(username, auth);
        perfilSesion.guardar(clavePerfil, armado);
        return armado;
    }

    private UsuarioActualDTO armar(String username, Authentication auth) {
        if (tieneRol(auth, RolesProperties.ADMIN)) {
            return admin(username);
        }
        if (tieneRol(auth, RolesProperties.DONANTE)) {
            return donante(username);
        }
        if (tieneRol(auth, roles.rolEntidad())) {
            return entidad(username);
        }
        return admin(username);   // inalcanzable: el provider solo deja entrar con alguno de los tres roles
    }

    private static boolean tieneRol(Authentication auth, String rol) {
        String buscado = "ROLE_" + rol.toUpperCase(Locale.ROOT);
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(buscado));
    }

    private UsuarioActualDTO admin(String username) {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Usuario", username);
        return new UsuarioActualDTO(username, iniciales(username), "ADMIN", "Administración", "/admin", datos, null, notificaciones.sinLeer("ADMIN"), null);
    }

    private UsuarioActualDTO donante(String username) {
        var perfil = Intento.de("perfil del donante", () -> donantes.perfilPortal("donante", username), null);
        if (perfil == null) return sinPerfil(username, "DONANTE", "Persona donante", "/donante");
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Email", perfil.email());
        if (perfil.documento() != null) datos.put("Documento", "DNI " + perfil.documento());
        String insignia = Intento.de("métricas",
                () -> etiquetaCategoria(incentivos.obtenerMetricas(UUID.fromString(perfil.id()))), null);
        return new UsuarioActualDTO(perfil.nombre(), iniciales(perfil.nombre()), "DONANTE", "Persona donante", "/donante",
                datos, insignia, notificaciones.sinLeer(perfil.id()), perfil.id());
    }

    private UsuarioActualDTO entidad(String username) {
        var perfil = Intento.de("perfil de la entidad", () -> donantes.perfilPortal("entidad", username), null);
        if (perfil == null) {
            return sinPerfil(username, "BENEFICIARIA", "Entidad beneficiaria", "/beneficiaria");
        }
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Email", perfil.email());
        if (perfil.telefono() != null) datos.put("Teléfono", perfil.telefono());
        return new UsuarioActualDTO(perfil.nombre(), iniciales(perfil.nombre()), "BENEFICIARIA",
                "Entidad beneficiaria", "/beneficiaria", datos, null, notificaciones.sinLeer(perfil.id()), perfil.id());
    }

    private UsuarioActualDTO sinPerfil(String username, String rol, String etiqueta, String rutaBase) {
        log.error("El usuario '{}' ({}) no coincide con ningún email en donantes-service: no se pudo asociar su perfil",
                username, rol);
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Usuario", username);
        datos.put("Aviso", "Tu cuenta no está asociada a un perfil. Contactá a administración.");
        return new UsuarioActualDTO(username, iniciales(username), rol, etiqueta, rutaBase, datos, null, 0, null);
    }

    public static String etiquetaCategoria(MetricasDTO metricas) {
        if (metricas == null || metricas.categoriaActual() == null) return null;
        return switch (metricas.categoriaActual()) {
            case "COLABORADOR" -> "Colaborador";
            case "SOSTENEDOR" -> "Sostenedor";
            case "TRANSFORMADOR" -> "Transformador";
            default -> metricas.categoriaActual();
        };
    }

    // "maria.paz@correo.com" -> MP ; "Ana Pérez" -> AP
    static String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "?";
        String[] partes = nombre.split("@")[0].trim().split("[^\\p{L}]+");
        String primera = partes[0].isEmpty() ? "?" : partes[0].substring(0, 1);
        String segunda = partes.length > 1 && !partes[1].isEmpty() ? partes[1].substring(0, 1) : "";
        return (primera + segunda).toUpperCase(Locale.ROOT);
    }
}
