package ar.edu.utn.frba.ddsi.donaTrack.controller;

import ar.edu.utn.frba.controller.CategoriaController;
import ar.edu.utn.frba.dtos.categoria.CategoriaCreateRequest;
import ar.edu.utn.frba.dtos.categoria.SubCategoriaCreateRequest;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogosPermisosTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean CategoriaService service() { return mock(CategoriaService.class); }
        @Bean CategoriaController controller(CategoriaService service) { return new CategoriaController(service); }
    }

    @Test void adminPuedeCrearYOtrosRolesNoAlteranElCatalogo() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(CategoriaController.class);
            var service = context.getBean(CategoriaService.class);
            var categoria = new CategoriaCreateRequest("Ropa", true, false);
            var sub = new SubCategoriaCreateRequest("Abrigos");
            for (String rol : List.of("DONANTE", "ENTIDAD", "CHOFER")) {
                SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        "qa", null, AuthorityUtils.createAuthorityList("ROLE_" + rol)));
                assertThrows(AccessDeniedException.class, () -> controller.create(categoria));
                assertThrows(AccessDeniedException.class, () -> controller.addSubCategoria(7L, sub));
            }
            verifyNoInteractions(service);
            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                    "admin", null, AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
            controller.create(categoria); controller.addSubCategoria(7L, sub);
            verify(service).create(categoria); verify(service).addSubCategoria(7L, sub);
        } finally { SecurityContextHolder.clearContext(); }
    }
}
