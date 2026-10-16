package ar.edu.utn.frba.config;

import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RolesRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import(AdminInicializador.class)
class AdminInicializadorTest {
    @Autowired AdminInicializador inicializador;
    @Autowired UsuariosRepository usuarios;
    @Autowired RolesRepository roles;
    @Autowired jakarta.persistence.EntityManager em;

    @BeforeEach void prepararBaseVacia() {
        // El runner también se ejecuta al arrancar el contexto de prueba.
        usuarios.deleteAll();
        roles.deleteAll();
        em.flush(); em.clear();
    }

    @Test void creaAdminConPasswordCifradaYRolEnUnaBaseVacia() {
        inicializador.run(null);
        em.flush(); em.clear();

        Usuario admin = usuarios.findByNombreDeUsuario("admin").orElseThrow();
        assertThat(admin.getNombre()).isEqualTo("Administrador");
        assertThat(admin.getContrasenia()).isNotEqualTo("admin");
        assertThat(new BCryptPasswordEncoder().matches("admin", admin.getContrasenia())).isTrue();
        assertThat(admin.getRoles()).extracting(Rol::getNombre).containsExactly("ADMIN");
    }

    @Test void noModificaUnAdminExistenteAunqueUseMayusculas() {
        Usuario existente = new Usuario();
        existente.setNombreDeUsuario("ADMIN");
        existente.setNombre("Nombre existente");
        existente.setContrasenia(new BCryptPasswordEncoder().encode("OtraClaveSegura123"));
        existente.setFotoUrl("/imagenes/foto.jpg");
        usuarios.saveAndFlush(existente);
        String password = existente.getContrasenia();
        em.clear();

        inicializador.run(null);
        em.flush(); em.clear();

        Usuario conservado = usuarios.findByNombreDeUsuario("ADMIN").orElseThrow();
        assertThat(conservado.getNombre()).isEqualTo("Nombre existente");
        assertThat(conservado.getContrasenia()).isEqualTo(password);
        assertThat(conservado.getFotoUrl()).isEqualTo("/imagenes/foto.jpg");
        assertThat(conservado.getRoles()).isEmpty();
        assertThat(usuarios.count()).isEqualTo(1);
        assertThat(roles.count()).isZero();
    }

    @Test void reutilizaElRolAdminSinDuplicarlo() {
        Rol rol = new Rol();
        rol.setNombre("ADMIN");
        roles.saveAndFlush(rol);

        inicializador.run(null);
        inicializador.run(null);
        em.flush(); em.clear();

        assertThat(usuarios.count()).isEqualTo(1);
        assertThat(roles.count()).isEqualTo(1);
        assertThat(usuarios.findByNombreDeUsuario("admin").orElseThrow().getRoles().getFirst().getId()).isEqualTo(rol.getId());
    }
}
