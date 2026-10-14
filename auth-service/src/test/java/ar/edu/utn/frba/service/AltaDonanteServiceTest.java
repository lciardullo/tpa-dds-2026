package ar.edu.utn.frba.service;

import ar.edu.utn.frba.controller.AltaDonanteController.Solicitud;
import ar.edu.utn.frba.entities.*;
import ar.edu.utn.frba.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AltaDonanteServiceTest {
    UsuariosRepository usuarios = mock(UsuariosRepository.class);
    RolesRepository roles = mock(RolesRepository.class);
    AltaDonanteService servicio = new AltaDonanteService(usuarios, roles);

    @Test void importacionConservaLaPasswordDeUnaCuentaExistente() {
        Usuario usuario = new Usuario();
        usuario.setSolicitudAltaId(UUID.randomUUID());
        String hash = new BCryptPasswordEncoder().encode("ClaveAnterior2026!");
        usuario.setContrasenia(hash);
        Rol rol = new Rol(); rol.setNombre("DONANTE"); usuario.agregarRol(rol);
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(usuario));
        assertFalse(servicio.importar(new Solicitud(UUID.randomUUID(), "Nombre CSV", "donante@example.com", "NuevaClave2026!")));
        assertEquals(hash, usuario.getContrasenia());
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test void importacionRecuperaLaMismaCuentaTrasRespuestaPerdida() {
        UUID solicitud = UUID.randomUUID();
        Usuario usuario = new Usuario(); usuario.setSolicitudAltaId(solicitud);
        usuario.setContrasenia(new BCryptPasswordEncoder().encode("ClavePrueba2026!"));
        Rol rol = new Rol(); rol.setNombre("DONANTE"); usuario.agregarRol(rol);
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(usuario));
        assertTrue(servicio.importar(new Solicitud(solicitud, "Prueba", "donante@example.com", "ClavePrueba2026!")));
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test void importacionNoTocaCuentasAdministradorasNiEntidades() {
        for (String nombre : java.util.List.of("ADMIN", "ENTIDAD")) {
            Usuario usuario = new Usuario(); Rol rol = new Rol(); rol.setNombre(nombre); usuario.agregarRol(rol);
            when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(usuario));
            assertThrows(ResponseStatusException.class, () -> servicio.validarImportacion("cuenta@example.com"));
            assertThrows(ResponseStatusException.class, () -> servicio.importar(new Solicitud(UUID.randomUUID(), "CSV", "cuenta@example.com", "ClavePrueba2026!")));
        }
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test void importacionValidaSolicitudAntesDeUsarla() {
        assertThrows(ResponseStatusException.class, () -> servicio.importar(null));
    }
    @Test void creaSoloDonanteConHashYRolAutomatico() {
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(roles.findByNombre("DONANTE")).thenReturn(Optional.empty());
        when(roles.save(any())).thenAnswer(i -> i.getArgument(0));
        when(usuarios.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        Usuario u = servicio.crear(new Solicitud(UUID.randomUUID(), "Prueba", "PERSONA@example.com", "ClavePrueba2026!"));
        assertEquals("persona@example.com", u.getNombreDeUsuario());
        assertTrue(new BCryptPasswordEncoder().matches("ClavePrueba2026!", u.getContrasenia()));
        assertEquals(1, u.getRoles().size());
        assertEquals("DONANTE", u.getRoles().getFirst().getNombre());
    }
    @Test void respuestaPerdidaSeRecuperaSinDuplicar() {
        UUID id = UUID.randomUUID();
        Usuario u = new Usuario(); u.setSolicitudAltaId(id);
        u.setContrasenia(new BCryptPasswordEncoder().encode("ClavePrueba2026!"));
        Rol r = new Rol(); r.setNombre("DONANTE"); u.agregarRol(r);
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(u));
        assertSame(u, servicio.crear(new Solicitud(id, "Prueba", "persona@example.com", "ClavePrueba2026!")));
        verify(usuarios, never()).saveAndFlush(any());
        assertThrows(ResponseStatusException.class, () -> servicio.crear(
                new Solicitud(UUID.randomUUID(), "Prueba", "persona@example.com", "ClavePrueba2026!")));
    }
    @Test void entidadTieneSoloSuRolYPasswordHasheada() {
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(roles.findByNombre("ENTIDAD")).thenReturn(Optional.empty());
        when(roles.save(any())).thenAnswer(i -> i.getArgument(0));
        when(usuarios.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        Usuario u = servicio.crearEntidad(new Solicitud(UUID.randomUUID(), "Entidad", "ENTIDAD@example.com", "ClavePrueba2026!"));
        assertEquals("entidad@example.com", u.getNombreDeUsuario());
        assertTrue(new BCryptPasswordEncoder().matches("ClavePrueba2026!", u.getContrasenia()));
        assertEquals(1, u.getRoles().size());
        assertEquals("ENTIDAD", u.getRoles().getFirst().getNombre());
    }
    @Test void reintentarEntidadNoCambiaRolDeUnaCuentaDonante() {
        UUID id = UUID.randomUUID();
        Usuario u = new Usuario(); u.setSolicitudAltaId(id);
        u.setContrasenia(new BCryptPasswordEncoder().encode("ClavePrueba2026!"));
        Rol r = new Rol(); r.setNombre("DONANTE"); u.agregarRol(r);
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(u));
        assertThrows(ResponseStatusException.class, () -> servicio.crearEntidad(
                new Solicitud(id, "Entidad", "entidad@example.com", "ClavePrueba2026!")));
        verify(usuarios, never()).saveAndFlush(any());
    }
    @Test void reintentarEntidadRecuperaElMismoIntento() {
        UUID id = UUID.randomUUID();
        Usuario u = new Usuario(); u.setSolicitudAltaId(id);
        u.setContrasenia(new BCryptPasswordEncoder().encode("ClavePrueba2026!"));
        Rol r = new Rol(); r.setNombre("ENTIDAD"); u.agregarRol(r);
        when(usuarios.findByNombreDeUsuarioIgnoreCase(anyString())).thenReturn(Optional.of(u));
        assertSame(u, servicio.crearEntidad(new Solicitud(id, "Entidad", "entidad@example.com", "ClavePrueba2026!")));
        verify(usuarios, never()).saveAndFlush(any());
    }
}
