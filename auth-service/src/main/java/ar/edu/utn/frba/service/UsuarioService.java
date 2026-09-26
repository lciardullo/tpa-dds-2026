package ar.edu.utn.frba.service;

import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RolesRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuariosRepository usuariosRepository;
    private final RolesRepository rolesRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuariosRepository usuariosRepository, RolesRepository rolesRepository) {
        this.usuariosRepository = usuariosRepository;
        this.rolesRepository = rolesRepository;
    }

    public Usuario crearUsuario(String nombre, String username, String password, List<String> nombresRoles) {
        if (nombre == null || nombre.isBlank() || username == null || username.isBlank()
                || password == null || password.length() < 12 || nombresRoles == null || nombresRoles.isEmpty()) {
            throw new IllegalArgumentException("Los datos del usuario no son válidos");
        }
        if (usuariosRepository.existsByNombreDeUsuario(username)) {
            throw new IllegalArgumentException("El nombre de usuario ya está registrado");
        }

        List<Rol> roles = nombresRoles.stream()
                .distinct()
                .map(nombreRol -> rolesRepository.findByNombre(nombreRol)
                        .orElseThrow(() -> new IllegalArgumentException("El rol no existe: " + nombreRol)))
                .toList();

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setNombreDeUsuario(username);
        usuario.setContrasenia(passwordEncoder.encode(password));
        roles.forEach(usuario::agregarRol);
        return usuariosRepository.save(usuario);
    }
}
