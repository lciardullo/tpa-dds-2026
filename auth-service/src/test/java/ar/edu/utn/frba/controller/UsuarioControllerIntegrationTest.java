package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RolesRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import ar.edu.utn.frba.service.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth-controller-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres"
})
@AutoConfigureMockMvc
class UsuarioControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UsuariosRepository usuariosRepository;
    @Autowired private RolesRepository rolesRepository;
    @Autowired private JwtUtil jwtUtil;

    private String adminToken;

    @BeforeEach
    void prepararDatos() {
        usuariosRepository.deleteAll();
        rolesRepository.deleteAll();

        Rol adminRol = new Rol();
        adminRol.setNombre("ADMIN");
        adminRol = rolesRepository.save(adminRol);

        Rol donanteRol = new Rol();
        donanteRol.setNombre("DONANTE");
        rolesRepository.save(donanteRol);

        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setNombreDeUsuario("admin");
        admin.setContrasenia(new BCryptPasswordEncoder().encode("ClaveAdminSegura123"));
        admin.agregarRol(adminRol);
        admin = usuariosRepository.save(admin);
        adminToken = jwtUtil.generarAccessToken(admin);
    }

    @Test
    void creaUsuarioCuandoElSolicitanteEsAdmin() throws Exception {
        mockMvc.perform(post("/api/auth/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ada Lovelace",
                                  "username": "ada",
                                  "password": "UnaClaveSegura123",
                                  "roles": ["DONANTE"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ada"))
                .andExpect(jsonPath("$.roles[0]").value("DONANTE"));

        Usuario creado = usuariosRepository.findByNombreDeUsuario("ada").orElseThrow();
        assertThat(new BCryptPasswordEncoder().matches("UnaClaveSegura123", creado.getContrasenia())).isTrue();
        assertThat(creado.getRoles()).extracting(Rol::getNombre).containsExactly("DONANTE");
    }
}
