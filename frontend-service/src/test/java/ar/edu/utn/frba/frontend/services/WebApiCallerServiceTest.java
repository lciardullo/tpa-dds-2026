package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class WebApiCallerServiceTest {
    private final AtomicReference<ClientRequest> request = new AtomicReference<>();
    private final WebApiCallerService caller = new WebApiCallerService(WebClient.builder()
            .exchangeFunction(r -> {
                request.set(r);
                return Mono.just(ClientResponse.create(HttpStatus.OK)
                        .header("Content-Type", "application/json").body("[]").build());
            }).build(), "secreto-interno", "ENTIDAD");

    @AfterEach void limpiar() { SecurityContextHolder.clearContext(); }

    private void usuario(String rol) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "persona@example.com", null, AuthorityUtils.createAuthorityList("ROLE_" + rol)));
    }

    @Test void lecturasDelDonanteUsanCredencialInterna() {
        usuario("DONANTE");
        caller.getList("http://donantes/perfiles", String.class);
        assertEquals("secreto-interno", request.get().headers().getFirst("X-API-Token"));
    }

    @Test void lecturasDeEntidadUsanCredencialInterna() {
        usuario("ENTIDAD");
        caller.get("http://donantes/perfiles", String.class);
        assertEquals("secreto-interno", request.get().headers().getFirst("X-API-Token"));
    }

    @Test void anonimoNoRecibeCredencialInterna() {
        caller.get("http://donantes/perfiles", String.class);
        assertNull(request.get().headers().getFirst("X-API-Token"));
    }

    @Test void adminConservaSuAutorizacionPorUsuario() {
        usuario("ADMIN");
        caller.get("http://donantes/perfiles", String.class);
        assertNull(request.get().headers().getFirst("X-API-Token"));
    }

    @Test void escrituraDelDonanteNoUsaPermisosDeServicio() {
        usuario("DONANTE");
        caller.post("http://donantes/perfiles", "datos", String.class);
        assertNull(request.get().headers().getFirst("X-API-Token"));
    }

    @Test void entidadPuedeEscribirPorElPortal() {
        usuario("ENTIDAD");
        caller.postDelPortal("http://donantes/necesidades", "datos", String.class);
        assertEquals("secreto-interno", request.get().headers().getFirst("X-API-Token"));
    }

    @Test void donanteNoPuedeRegistrarNecesidadesPorElPortal() {
        usuario("DONANTE");
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> caller.postDelPortal("http://donantes/necesidades", "datos", String.class));
        assertNull(request.get());
    }

    @Test void anonimoNoPuedeEscribirPorElPortal() {
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> caller.patchDelPortal("http://notificaciones/1/leida", null, String.class));
        assertNull(request.get());
    }

    @Test void donantePuedeMarcarLasNotificacionesDelPortal() {
        usuario("DONANTE");
        caller.patchDelPortal("http://notificaciones/1/leida", null, String.class);
        assertEquals("secreto-interno", request.get().headers().getFirst("X-API-Token"));
    }
}
