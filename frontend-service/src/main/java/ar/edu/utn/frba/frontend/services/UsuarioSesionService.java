package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.dto.MedioContactoDTO;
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
import java.util.List;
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
        List<DonantePersonaDTO> personas = Intento.de("personas", donantes::obtenerPersonas, List.<DonantePersonaDTO>of());
        DonantePersonaDTO persona = personas.stream().filter(p -> coincide(p.email(), username)).findFirst().orElse(null);
        DonantePersonaJuridicaDTO juridica = null;
        if (persona == null) {
            List<DonantePersonaJuridicaDTO> juridicas = Intento.de("personas jurídicas", donantes::obtenerPersonasJuridicas,
                    List.<DonantePersonaJuridicaDTO>of());
            juridica = juridicas.stream().filter(j -> coincide(j.email(), username)).findFirst().orElse(null);
        }

        UUID id;
        String nombre;
        Map<String, String> datos = new LinkedHashMap<>();
        if (persona != null) {
            id = persona.id();
            nombre = persona.nombre() + " " + persona.apellido();
            datos.put("Email", persona.email().valor());
            datos.put("Documento", "DNI " + persona.dni());
        } else if (juridica != null) {
            id = juridica.id();
            nombre = juridica.razonSocial();
            datos.put("Email", juridica.email().valor());
        } else {
            return sinPerfil(username, "DONANTE", "Persona donante", "/donante");
        }

        String idTexto = id != null ? id.toString() : null;
        String insignia = id == null ? null : Intento.de("métricas", () -> etiquetaCategoria(incentivos.obtenerMetricas(id)), null);
        return new UsuarioActualDTO(nombre, iniciales(nombre), "DONANTE", "Persona donante", "/donante",
                datos, insignia, notificaciones.sinLeer(idTexto), idTexto);
    }

    private UsuarioActualDTO entidad(String username) {
        List<EntidadBeneficiariaDTO> entidades = Intento.de("entidades", donantes::obtenerEntidadesBeneficiarias,
                List.<EntidadBeneficiariaDTO>of());
        EntidadBeneficiariaDTO entidad = entidades.stream()
                .filter(e -> e.mails() != null && e.mails().stream().anyMatch(m -> m != null && coincide(m.valor(), username)))
                .findFirst().orElse(null);
        if (entidad == null) {
            return sinPerfil(username, "BENEFICIARIA", "Entidad beneficiaria", "/beneficiaria");
        }
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Email", entidad.mails().get(0).valor());
        if (entidad.telefono() != null) datos.put("Teléfono", entidad.telefono().valor());
        String idTexto = String.valueOf(entidad.id());
        return new UsuarioActualDTO(entidad.razonSocial(), iniciales(entidad.razonSocial()), "BENEFICIARIA",
                "Entidad beneficiaria", "/beneficiaria", datos, null, notificaciones.sinLeer(idTexto), idTexto);
    }

    private UsuarioActualDTO sinPerfil(String username, String rol, String etiqueta, String rutaBase) {
        log.error("El usuario '{}' ({}) no coincide con ningún email en donantes-service: no se pudo asociar su perfil",
                username, rol);
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Usuario", username);
        datos.put("Aviso", "Tu cuenta no está asociada a un perfil. Contactá a administración.");
        return new UsuarioActualDTO(username, iniciales(username), rol, etiqueta, rutaBase, datos, null, 0, null);
    }

    private static boolean coincide(MedioContactoDTO medio, String username) {
        return medio != null && coincide(medio.valor(), username);
    }

    private static boolean coincide(String email, String username) {
        return email != null && username != null && email.trim().equalsIgnoreCase(username.trim());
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
