package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.DonacionController;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DonacionesAsignadasPermisosTest {
    @Configuration
    @EnableMethodSecurity
    static class Config {
        @Bean DonacionService servicio() {
            DonacionService service = mock(DonacionService.class);
            when(service.findSegmentadasAsignadas()).thenReturn(List.of());
            return service;
        }
        @Bean DonacionController controller(DonacionService service) { return new DonacionController(service); }
    }

    @AfterEach void limpiar() { SecurityContextHolder.clearContext(); }

    private void autenticar(String rol) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "prueba", null, AuthorityUtils.createAuthorityList("ROLE_" + rol)));
    }

    @Test void adminPuedeConsultarAsignadas() {
        autenticar("ADMIN");
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            assertTrue(context.getBean(DonacionController.class).getSegmentadasAsignadas().isEmpty());
            verify(context.getBean(DonacionService.class)).findSegmentadasAsignadas();
        }
    }

    @Test void soloAdminPuedeMarcarUnaDonacionVencida() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(DonacionController.class);
            for (String rol : List.of("SERVICE", "DONANTE", "ENTIDAD_BENEFICIARIA")) {
                autenticar(rol);
                assertThrows(AccessDeniedException.class, () -> controller.marcarVencida(71L));
            }
            verify(context.getBean(DonacionService.class), never()).marcarVencida(71L);
            autenticar("ADMIN"); controller.marcarVencida(71L);
            verify(context.getBean(DonacionService.class)).marcarVencida(71L);
        }
    }

    @Test void servicioInternoConservaElAcceso() {
        autenticar("SERVICE");
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            assertTrue(context.getBean(DonacionController.class).getSegmentadasAsignadas().isEmpty());
        }
    }

    @Test void donanteNoPuedeConsultarTodasLasAsignaciones() {
        autenticar("DONANTE");
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            assertThrows(AccessDeniedException.class,
                    () -> context.getBean(DonacionController.class).getSegmentadasAsignadas());
            verify(context.getBean(DonacionService.class), never()).findSegmentadasAsignadas();
        }
    }
}
