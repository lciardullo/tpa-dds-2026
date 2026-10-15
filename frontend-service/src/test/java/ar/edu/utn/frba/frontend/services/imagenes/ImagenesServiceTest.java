package ar.edu.utn.frba.frontend.services.imagenes;

import ar.edu.utn.frba.frontend.services.UsuarioSesionService;
import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImagenesServiceTest {
    ImagenesStorage storage = mock(ImagenesStorage.class);
    UsuarioSesionService usuarios = mock(UsuarioSesionService.class);
    ImagenesService service = new ImagenesService(storage, usuarios);
    @AfterEach void limpiar() { SecurityContextHolder.clearContext(); }
    void login(String nombre, String rol) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(nombre, "", List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }
    @Test void unaFotoPrivadaSoloSeSirveAPropietarioAdminYParticipantes() {
        var imagen = new ImagenesStorage.Imagen("foto.jpg", "image/jpeg", "entidad", false, Set.of("DONANTE:7"), java.time.Instant.now());
        when(storage.obtener("foto.jpg")).thenReturn(imagen);
        assertThrows(NoSuchElementException.class, () -> service.paraLectura("foto.jpg"));
        login("otro", "DONANTE");
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Otro", "O", "DONANTE", "", "/donante", Map.of(), null, 0, "8"));
        assertThrows(NoSuchElementException.class, () -> service.paraLectura("foto.jpg"));
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Donante", "D", "DONANTE", "", "/donante", Map.of(), null, 0, "7"));
        assertEquals(imagen, service.paraLectura("foto.jpg"));
        login("entidad", "ENTIDAD"); assertEquals(imagen, service.paraLectura("foto.jpg"));
        login("admin", "ADMIN"); assertEquals(imagen, service.paraLectura("foto.jpg"));
    }
    @Test void unaFotoPublicaSePuedeLeerSinSesionYNoSePuedeSubirSinSesion() {
        var imagen = new ImagenesStorage.Imagen("foto.jpg", "image/jpeg", "entidad", true, Set.of(), java.time.Instant.now());
        when(storage.obtener("foto.jpg")).thenReturn(imagen);
        assertEquals(imagen, service.paraLectura("foto.jpg"));
        assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> service.guardar(null, true, Set.of()));
    }
}
