package ar.edu.utn.frba.config;

import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RolesRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminInicializador implements ApplicationRunner {
    private final UsuariosRepository usuarios;
    private final RolesRepository roles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarios.findByNombreDeUsuarioIgnoreCase("admin").isPresent()) return;

        Rol rolAdmin = roles.findByNombre("ADMIN").orElseGet(() -> {
            Rol nuevo = new Rol();
            nuevo.setNombre("ADMIN");
            return roles.save(nuevo);
        });
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setNombreDeUsuario("admin");
        admin.setContrasenia(encoder.encode("admin"));
        admin.agregarRol(rolAdmin);
        usuarios.save(admin);
    }
}
