package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.config.SecurityConfig;
import ar.edu.utn.frba.integration.traccar.PosicionTraccarRequest;
import ar.edu.utn.frba.security.ApiTokenFilter;
import ar.edu.utn.frba.security.JwtAuthenticationFilter;
import ar.edu.utn.frba.security.JwtTokenValidator;
import ar.edu.utn.frba.service.monitoreo.imp.RecepcionTraccarService;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TraccarHttpTest.Config.class)
@AutoConfigureMockMvc
class TraccarHttpTest {
    @Configuration
    @EnableAutoConfiguration
    @Import({SecurityConfig.class, TraccarController.class})
    static class Config {
        @Bean ApiTokenFilter apiTokenFilter() { return new ApiTokenFilter("token-interno-prueba"); }
        @Bean JwtTokenValidator validator() { return mock(JwtTokenValidator.class); }
        @Bean JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator validator) {
            return new JwtAuthenticationFilter(validator);
        }
    }

    @Autowired MockMvc mvc;
    @Autowired JwtTokenValidator validator;
    @MockitoBean RecepcionTraccarService recepcion;
    private static final String URL = "/api/v1/logistica/monitoreo/traccar";
    private static final String JSON = """
            {"device":{"id":3,"uniqueId":"celular-1","name":"Camion"},
             "position":{"id":9,"valid":true,"latitude":-34.6,"longitude":-58.4,
                         "speed":10,"fixTime":"2026-10-15T20:00:00Z","attributes":{}}}
            """;

    @Test void recibeElContratoRealSoloConElTokenDeServicio() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(JSON)).andExpect(status().isUnauthorized());
        mvc.perform(post(URL).header("X-API-Token", "incorrecto").contentType("application/json").content(JSON))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(recepcion);
        mvc.perform(post(URL).header("X-API-Token", "token-interno-prueba").contentType("application/json").content(JSON))
                .andExpect(status().isNoContent());
        var captor = org.mockito.ArgumentCaptor.forClass(PosicionTraccarRequest.class);
        verify(recepcion).recibir(captor.capture());
        assertEquals("celular-1", captor.getValue().device().uniqueId());
        assertEquals(Instant.parse("2026-10-15T20:00:00Z"), captor.getValue().position().fixTime());
    }

    @Test void unDonanteAutenticadoNoPuedeInyectarUbicaciones() throws Exception {
        var claims = Jwts.claims(); claims.setSubject("donante"); claims.put("roles", List.of("DONANTE"));
        when(validator.validarYObtenerClaims("jwt-prueba")).thenReturn(claims);
        mvc.perform(post(URL).header("Authorization", "Bearer jwt-prueba").contentType("application/json").content(JSON))
                .andExpect(status().isForbidden());
        verifyNoInteractions(recepcion);
    }
}
