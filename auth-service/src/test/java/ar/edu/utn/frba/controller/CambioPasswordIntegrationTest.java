package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.RefreshTokensRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import ar.edu.utn.frba.service.LoginRateLimiter;
import ar.edu.utn.frba.service.LoginService;
import ar.edu.utn.frba.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cambio-password-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres"
})
@AutoConfigureMockMvc
class CambioPasswordIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UsuariosRepository usuarios;
    @Autowired RefreshTokensRepository tokens;
    @Autowired RefreshTokenService refresh;
    @Autowired LoginService login;
    @Autowired LoginRateLimiter limiter;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private static final String ACTUAL = "ClaveActualSegura123";
    private static final String NUEVA = "ClaveNuevaSegura456";

    @BeforeEach void preparar() {
        tokens.deleteAll();
        usuarios.deleteAll();
        limiter.registrarExito("127.0.0.1");
        var usuario = new Usuario();
        usuario.setNombreDeUsuario("persona@correo.com");
        usuario.setContrasenia(encoder.encode(ACTUAL));
        usuarios.save(usuario);
    }

    private String datos(String email, String actual, String nueva, String confirmacion) {
        return """
                {"email":"%s","passwordActual":"%s","passwordNueva":"%s","confirmacion":"%s"}
                """.formatted(email, actual, nueva, confirmacion);
    }

    @Test void cambiaSinSesionValidaLaNuevaClaveYRevocaRefresh() throws Exception {
        String token = refresh.generarPara("persona@correo.com");
        mvc.perform(post("/api/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .content(datos("PERSONA@correo.com", ACTUAL, NUEVA, NUEVA)))
                .andExpect(status().isNoContent());
        assertThat(login.autenticarUsuario("persona@correo.com", NUEVA)).isNotNull();
        assertThatThrownBy(() -> login.autenticarUsuario("persona@correo.com", ACTUAL)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> refresh.rotar(token)).isInstanceOf(IllegalArgumentException.class);
        assertThat(usuarios.findByNombreDeUsuario("persona@correo.com").orElseThrow().getContrasenia()).isNotEqualTo(NUEVA);
    }

    @Test void rechazaDatosInvalidosSinCambiarLaClave() throws Exception {
        for (String body : new String[]{
                datos("persona@correo.com", ACTUAL, NUEVA, "otra"),
                datos("persona@correo.com", ACTUAL, "corta", "corta"),
                datos("persona@correo.com", ACTUAL, ACTUAL, ACTUAL),
                datos("persona@correo.com", ACTUAL, "á".repeat(37), "á".repeat(37)),
                datos("invalido", ACTUAL, NUEVA, NUEVA), "{}"}) {
            mvc.perform(post("/api/auth/password").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(login.autenticarUsuario("persona@correo.com", ACTUAL)).isNotNull();
    }

    @Test void noDistingueCuentaInexistenteDeClaveIncorrectaYLimitaIntentos() throws Exception {
        for (int i = 0; i < 5; i++) {
            String email = i % 2 == 0 ? "persona@correo.com" : "inexistente@correo.com";
            mvc.perform(post("/api/auth/password").contentType(MediaType.APPLICATION_JSON)
                            .content(datos(email, "incorrecta", NUEVA, NUEVA)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.mensaje").value("Correo o contraseña actual incorrectos."));
        }
        mvc.perform(post("/api/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .content(datos("persona@correo.com", ACTUAL, NUEVA, NUEVA)))
                .andExpect(status().isTooManyRequests());
        assertThat(login.autenticarUsuario("persona@correo.com", ACTUAL)).isNotNull();
    }
}
