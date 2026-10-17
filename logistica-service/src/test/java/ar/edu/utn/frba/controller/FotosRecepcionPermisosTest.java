package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.AccionEntrega;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import ar.edu.utn.frba.service.entregaService.Interface.EntregaService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FotosRecepcionPermisosTest {
    @Test void soloAdminPuedeResolverRevisionInclusoSiSeUsaElTokenDeServicio() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(RutaController.class);
            for (var accion : List.of(AccionEntrega.RESOLVER_EN_DEPOSITO, AccionEntrega.RESOLVER_ASIGNADA, AccionEntrega.RESOLVER_ENTREGADA)) {
                var request = new ActualizarEntregaRequest(accion, null, "Verificado", null);
                for (String autoridad : List.of("ROLE_SERVICE", "INICIAR_RUTA", "CONFIRMAR_RECEPCION")) {
                    SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                            "usuario", null, AuthorityUtils.createAuthorityList(autoridad)));
                    assertEquals(403, assertThrows(ResponseStatusException.class,
                            () -> controller.actualizarEntrega(1L, 10L, request)).getStatusCode().value());
                }
                SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        "admin", null, AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
                controller.actualizarEntrega(1L, 10L, request);
                verify(context.getBean(RutaService.class)).actualizarEntrega(1L, 10L, request);
            }
        } finally { SecurityContextHolder.clearContext(); }
    }
    @Test void soloElPortalInternoPuedeConfirmarLaRecepcionDeLaEntidad() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(RutaController.class);
            var request = new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR_RECEPCION, null, null, null);
            for (String autoridad : List.of("ROLE_ADMIN", "INICIAR_RUTA", "CONFIRMAR_RECEPCION")) {
                SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        "usuario", null, AuthorityUtils.createAuthorityList(autoridad)));
                assertEquals(403, assertThrows(ResponseStatusException.class,
                        () -> controller.actualizarEntrega(1L, 10L, request)).getStatusCode().value());
            }
            verifyNoInteractions(context.getBean(RutaService.class));
            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                    "portal", null, AuthorityUtils.createAuthorityList("ROLE_SERVICE")));
            controller.actualizarEntrega(1L, 10L, request);
            verify(context.getBean(RutaService.class)).actualizarEntrega(1L, 10L, request);
        } finally { SecurityContextHolder.clearContext(); }
    }
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean RutaService rutas() { return mock(RutaService.class); }
        @Bean EntregaService entregas() { return mock(EntregaService.class); }
        @Bean RutaController rutaController(RutaService service) { return new RutaController(service); }
        @Bean EntregaController entregaController(EntregaService service) { return new EntregaController(service); }
    }
    @Test void adminPuedeRegistrarEstadoPeroNoIntroducirFotosPorNingunEndpoint() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                    "admin", null, AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
            var rutas = context.getBean(RutaController.class);
            var entregas = context.getBean(EntregaController.class);
            var fotos = List.of("/imagenes/9d637d09-adc7-4040-aef9-fb83229a7766.jpg");
            assertThrows(AccessDeniedException.class, () -> entregas.actualizarFotos(10L, new EntregaController.FotosRequest(fotos, false)));
            var error = assertThrows(ResponseStatusException.class, () -> rutas.actualizarEntrega(1L, 10L,
                    new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR, null, null, null, fotos, false)));
            assertEquals(403, error.getStatusCode().value());
            verifyNoInteractions(context.getBean(RutaService.class), context.getBean(EntregaService.class));
            var estado = new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR, null, null, null);
            rutas.actualizarEntrega(1L, 10L, estado);
            verify(context.getBean(RutaService.class)).actualizarEntrega(1L, 10L, estado);
        } finally { SecurityContextHolder.clearContext(); }
    }
}
