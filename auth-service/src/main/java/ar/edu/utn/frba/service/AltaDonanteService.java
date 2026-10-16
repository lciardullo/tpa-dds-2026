package ar.edu.utn.frba.service;

import ar.edu.utn.frba.controller.AltaDonanteController.Solicitud;
import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RolesRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
public class AltaDonanteService {
    private final UsuariosRepository usuarios;
    private final RolesRepository roles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public AltaDonanteService(UsuariosRepository usuarios, RolesRepository roles) {
        this.usuarios = usuarios;
        this.roles = roles;
    }
    public boolean disponible(String username) {
        return usuarios.findByNombreDeUsuarioIgnoreCase(normalizar(username)).isEmpty();
    }

    public void validarVinculo(String username, String password, String nombreRol) {
        Usuario existente = usuarios.findByNombreDeUsuarioIgnoreCase(normalizar(username))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya no existe"));
        if (existente.getRoles().isEmpty() || existente.getRoles().stream().anyMatch(r ->
                !java.util.Set.of("DONANTE", "ENTIDAD").contains(r.getNombre()))
                || existente.getRoles().stream().anyMatch(r -> nombreRol.equals(r.getNombre()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya tiene ese perfil o no admite vincular perfiles del portal");
        }
        if (password == null || !encoder.matches(password, existente.getContrasenia())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Para vincular el perfil, ingresá la contraseña actual de la cuenta");
        }
    }

    public void validarImportacion(String username) {
        Usuario usuario = usuarios.findByNombreDeUsuarioIgnoreCase(normalizar(username)).orElse(null);
        if (usuario != null && (usuario.getRoles().size() != 1
                || !"DONANTE".equals(usuario.getRoles().getFirst().getNombre()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email pertenece a una cuenta que no es exclusivamente donante");
        }
    }

    @Transactional
    public boolean importar(Solicitud solicitud) {
        validarSolicitud(solicitud);
        validarImportacion(solicitud.username());
        Usuario existente = usuarios.findByNombreDeUsuarioIgnoreCase(normalizar(solicitud.username())).orElse(null);
        if (existente == null) { crearConRol(solicitud, "DONANTE"); return true; }
        // Un reintento de esta misma fila puede recuperar las credenciales de una respuesta perdida.
        return solicitud.solicitudId().equals(existente.getSolicitudAltaId())
                && encoder.matches(solicitud.password(), existente.getContrasenia());
    }
    @Transactional
    public Usuario crear(Solicitud s) {
        return crearConRol(s, "DONANTE");
    }

    // El registro público solo crea cuentas nuevas o recupera su propio intento.
    // La vinculación de una cuenta existente sigue siendo una operación administrativa.
    public void validarRegistroPublico(Solicitud s) {
        validarSolicitud(s);
        Usuario existente = usuarios.findByNombreDeUsuarioIgnoreCase(normalizar(s.username())).orElse(null);
        if (existente != null && (!s.solicitudId().equals(existente.getSolicitudAltaId())
                || !encoder.matches(s.password(), existente.getContrasenia())
                || existente.getRoles().size() != 1
                || !"DONANTE".equals(existente.getRoles().getFirst().getNombre()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya tiene una cuenta. Iniciá sesión o contactá a administración.");
        }
    }

    @Transactional
    public Usuario registrarPublico(Solicitud s) {
        validarRegistroPublico(s);
        return crearConRol(s, "DONANTE");
    }
    @Transactional
    public Usuario crearEntidad(Solicitud s) {
        return crearConRol(s, "ENTIDAD");
    }
    private Usuario crearConRol(Solicitud s, String nombreRol) {
        validarSolicitud(s);
        String email = normalizar(s.username());
        Usuario existente = usuarios.findByNombreDeUsuarioIgnoreCase(email).orElse(null);
        if (existente != null) {
            UUID intento = existente.getSolicitudesAltaRol().get(nombreRol);
            if (intento == null && existente.getSolicitudesAltaRol().isEmpty()) intento = existente.getSolicitudAltaId();
            if (s.solicitudId().equals(intento)
                    && encoder.matches(s.password(), existente.getContrasenia())
                    && existente.getRoles().stream().anyMatch(r -> nombreRol.equals(r.getNombre()))) {
                return existente;
            }
            // Cada perfil tiene su propio intento: recuperamos respuestas perdidas sin duplicar roles.
            if (s.solicitudId().equals(existente.getSolicitudAltaId())
                    || existente.getSolicitudesAltaRol().containsValue(s.solicitudId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El intento pertenece a otro perfil");
            }
            validarVinculo(email, s.password(), nombreRol);
            if (existente.getSolicitudesAltaRol().isEmpty() && existente.getSolicitudAltaId() != null) {
                for (Rol anterior : existente.getRoles()) existente.getSolicitudesAltaRol().put(anterior.getNombre(), existente.getSolicitudAltaId());
            }
            existente.agregarRol(obtenerRol(nombreRol));
            existente.getSolicitudesAltaRol().put(nombreRol, s.solicitudId());
            return usuarios.saveAndFlush(existente);
        }
        Rol rol = obtenerRol(nombreRol);
        Usuario nuevo = new Usuario();
        nuevo.setNombre(s.nombre().trim());
        nuevo.setNombreDeUsuario(email);
        nuevo.setContrasenia(encoder.encode(s.password()));
        nuevo.setSolicitudAltaId(s.solicitudId());
        nuevo.getSolicitudesAltaRol().put(nombreRol, s.solicitudId());
        nuevo.agregarRol(rol);
        return usuarios.saveAndFlush(nuevo);
    }

    private Rol obtenerRol(String nombre) {
        return roles.findByNombre(nombre).orElseGet(() -> {
            Rol nuevo = new Rol(); nuevo.setNombre(nombre); return roles.save(nuevo);
        });
    }

    private void validarSolicitud(Solicitud s) {
        if (s == null || s.solicitudId() == null || s.nombre() == null || s.nombre().isBlank()
                || s.password() == null || s.password().length() < 12
                || s.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de alta inválidos");
        }
    }
    private String normalizar(String email) {
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email inválido");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
