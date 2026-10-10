package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.entities.Permiso;
import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class UsuariosRepositoryTest {
    @Autowired private UsuariosRepository usuariosRepository;
    @Autowired private RolesRepository rolesRepository;
    @Autowired private PermisosRepository permisosRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void creaUnUsuarioConSusRolesYPermisos() {
        Permiso permiso = new Permiso();
        permiso.setNombre("GESTIONAR_DONACIONES");
        permiso = permisosRepository.save(permiso);

        Rol rol = new Rol();
        rol.setNombre("DONANTE");
        rol.agregarPermiso(permiso);
        rol = rolesRepository.save(rol);

        Usuario usuario = new Usuario();
        usuario.setNombre("Ada Lovelace");
        usuario.setNombreDeUsuario("ada");
        usuario.setContrasenia(new BCryptPasswordEncoder().encode("secreta"));
        usuario.agregarRol(rol);
        usuariosRepository.saveAndFlush(usuario);

        entityManager.clear();
        Usuario recuperado = usuariosRepository.findByNombreDeUsuario("ada").orElseThrow();

        assertThat(recuperado.getNombre()).isEqualTo("Ada Lovelace");
        assertThat(recuperado.getRoles()).singleElement().satisfies(rolRecuperado -> {
            assertThat(rolRecuperado.getNombre()).isEqualTo("DONANTE");
            assertThat(rolRecuperado.getPermisos()).extracting(Permiso::getNombre)
                    .containsExactly("GESTIONAR_DONACIONES");
        });
    }
}
