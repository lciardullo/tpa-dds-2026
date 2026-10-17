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
        "spring.datasource.url=jdbc:h2:mem:alta-donante-controller-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres"
})
@AutoConfigureMockMvc
class AltaDonanteControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UsuariosRepository usuariosRepository;
    @Autowired private RolesRepository rolesRepository;
    @Autowired private JwtUtil jwtUtil;

    private String adminToken;

    @Test void registroPublicoCreaSoloDonantePermiteLoginYReintentaSinDuplicar() throws Exception {
        String body = """
                {"solicitudId":"a1212722-57ac-4ef6-ac31-073bbff28e70", "nombre":"Donante público",
                 "username":"publico@example.com", "password":"ClavePrueba2026!", "roles":["ADMIN"]}
                """;
        mockMvc.perform(post("/api/auth/registro-donante/validar").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/auth/registro-donante").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk());
        }
        var usuario = usuariosRepository.findByNombreDeUsuario("publico@example.com").orElseThrow();
        assertThat(usuario.getRoles()).extracting(Rol::getNombre).containsExactly("DONANTE");
        mockMvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"publico@example.com\",\"password\":\"ClavePrueba2026!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
        mockMvc.perform(post("/api/auth/registro-donante").contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("a1212722", "b1212722"))).andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/registro-donante").contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("ClavePrueba2026!", "OtraClave2026!"))).andExpect(status().isConflict());
        assertThat(usuariosRepository.count()).isEqualTo(2);
    }

    @Test void importacionPorLotesExigeAdminYNoPermiteSolicitarOtrosRoles() throws Exception {
        String solicitud = """
                {"solicitudId":"11212722-57ac-4ef6-ac31-073bbff28e70","nombre":"Prueba lote",
                 "username":"lote@example.com","password":"ClavePrueba2026!","roles":["ADMIN"]}
                """;
        String lote = "[" + solicitud + "]";
        mockMvc.perform(post("/api/auth/donantes/importacion/lote").contentType(MediaType.APPLICATION_JSON).content(lote)).andExpect(status().is4xxClientError());
        Usuario soloDonante = new Usuario(); soloDonante.setNombreDeUsuario("solo-donante@example.com");
        Rol rol = new Rol(); rol.setNombre("DONANTE"); soloDonante.agregarRol(rol);
        String token = jwtUtil.generarAccessToken(soloDonante);
        for (String endpoint : java.util.List.of("lote", "validar-lote")) {
            mockMvc.perform(post("/api/auth/donantes/importacion/"+endpoint).header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                    .contentType(MediaType.APPLICATION_JSON).content(endpoint.equals("lote") ? lote : "[\"lote@example.com\"]")).andExpect(status().isForbidden());
        }
        mockMvc.perform(post("/api/auth/donantes/importacion/lote").header(HttpHeaders.AUTHORIZATION,"Bearer "+adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(lote)).andExpect(status().isOk()).andExpect(jsonPath("$[0].credencialesGeneradas").value(true));
        assertThat(usuariosRepository.findByNombreDeUsuario("lote@example.com").orElseThrow().getRoles()).extracting(Rol::getNombre).containsExactly("DONANTE");
        String excedido = "[" + String.join(",", java.util.Collections.nCopies(501,solicitud)) + "]";
        mockMvc.perform(post("/api/auth/donantes/importacion/lote").header(HttpHeaders.AUTHORIZATION,"Bearer "+adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(excedido)).andExpect(status().isBadRequest());
        assertThat(usuariosRepository.count()).isEqualTo(2);
    }

    @Test void mismoEmailVinculaDosPerfilesSoloConAdminYPasswordActual() throws Exception {
        String donante = """
                {"solicitudId":"91212722-57ac-4ef6-ac31-073bbff28e70", "nombre":"Donante",
                 "username":"ambos@example.com", "password":"ClavePrueba2026!"}
                """;
        mockMvc.perform(post("/api/auth/donantes").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(donante)).andExpect(status().isOk());
        Usuario original = usuariosRepository.findByNombreDeUsuario("ambos@example.com").orElseThrow();
        String entidad = donante.replace("91212722", "81212722").replace("Donante", "Entidad");
        mockMvc.perform(post("/api/auth/entidades/validar-vinculo")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.generarAccessToken(original))
                .contentType(MediaType.APPLICATION_JSON).content(entidad)).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/auth/entidades/validar-vinculo").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(entidad.replace("ClavePrueba2026!", "ClaveDiferente2026!"))).andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/entidades/validar-vinculo").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(entidad)).andExpect(status().isOk());
        for (int i = 0; i < 2; i++) mockMvc.perform(post("/api/auth/entidades").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(entidad)).andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", org.hamcrest.Matchers.containsInAnyOrder("DONANTE", "ENTIDAD")));
        Usuario ambos = usuariosRepository.findByNombreDeUsuario("ambos@example.com").orElseThrow();
        assertThat(ambos.getId()).isEqualTo(original.getId());
        assertThat(ambos.getContrasenia()).isEqualTo(original.getContrasenia());
        assertThat(usuariosRepository.count()).isEqualTo(2);
        mockMvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"ambos@example.com\",\"password\":\"ClavePrueba2026!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void importacionCreaCuentaPermiteLoginYNoReemplazaPasswordAlReimportar() throws Exception {
        String body = """
                {"solicitudId":"61212722-57ac-4ef6-ac31-073bbff28e70", "nombre":"Donante CSV",
                 "username":"csv@example.com", "password":"Dt_ClaveAleatoria2026!"}
                """;
        mockMvc.perform(post("/api/auth/donantes/importacion").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is4xxClientError());
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/auth/donantes/importacion").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.credencialesGeneradas").value(true));
        }
        mockMvc.perform(post("/api/auth/donantes/importacion").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(body.replace("61212722", "71212722").replace("Dt_ClaveAleatoria2026!", "OtraClaveAleatoria2026!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.credencialesGeneradas").value(false));
        mockMvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"csv@example.com\",\"password\":\"Dt_ClaveAleatoria2026!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
        Usuario usuario = usuariosRepository.findByNombreDeUsuario("csv@example.com").orElseThrow();
        mockMvc.perform(post("/api/auth/donantes/importacion").header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.generarAccessToken(usuario))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        assertThat(usuariosRepository.count()).isEqualTo(2);
    }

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
    void altaDeEntidadSoloAdmiteAdminYPermiteLogin() throws Exception {
        String body = """
                {"solicitudId":"51212722-57ac-4ef6-ac31-073bbff28e70", "nombre":"Entidad prueba",
                 "username":"entidad@example.com", "password":"ClavePrueba2026!"}
                """;
        mockMvc.perform(post("/api/auth/entidades").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is4xxClientError());
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/auth/entidades")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.roles[0]").value("ENTIDAD"));
        }
        assertThat(usuariosRepository.count()).isEqualTo(2);
        Usuario entidad = usuariosRepository.findByNombreDeUsuario("entidad@example.com").orElseThrow();
        mockMvc.perform(post("/api/auth/entidades")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.generarAccessToken(entidad))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"entidad@example.com\",\"password\":\"ClavePrueba2026!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void soloAdminPuedeCrearYReintentarElAlta() throws Exception {
        String body = """
                {"solicitudId":"31212722-57ac-4ef6-ac31-073bbff28e70", "nombre":"Donante prueba",
                 "username":"donante@example.com", "password":"ClavePrueba2026!"}
                """;
        mockMvc.perform(post("/api/auth/donantes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is4xxClientError());
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/auth/donantes")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.roles[0]").value("DONANTE"));
        }
        assertThat(usuariosRepository.count()).isEqualTo(2);
        Usuario donante = usuariosRepository.findByNombreDeUsuario("donante@example.com").orElseThrow();
        mockMvc.perform(post("/api/auth/donantes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.generarAccessToken(donante))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }
}
