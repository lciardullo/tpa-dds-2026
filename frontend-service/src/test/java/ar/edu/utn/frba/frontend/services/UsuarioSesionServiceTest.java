package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaCreateDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.dto.MedioContactoDTO;
import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.security.PerfilSesion;
import ar.edu.utn.frba.frontend.security.RolesProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioSesionServiceTest {

    private DonantesApiService donantes;
    private UsuarioSesionService servicio;

    @BeforeEach
    void setUp() {
        donantes = mock(DonantesApiService.class);
        when(donantes.obtenerPersonas()).thenReturn(List.of());
        when(donantes.obtenerPersonasJuridicas()).thenReturn(List.of());
        when(donantes.obtenerEntidadesBeneficiarias()).thenReturn(List.of());
        servicio = new UsuarioSesionService(donantes, mock(IncentivosApiService.class), mock(NotificacionesVistaService.class),
                new PerfilSesion(), new RolesProperties("ENTIDAD"));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private void loguear(String username, String rol) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }

    @Test
    void sinLoginNoHayUsuario() {
        assertNull(servicio.actual());
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("k", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
        assertNull(servicio.actual());
    }

    @Test
    void donanteSeVinculaPorEmailSinImportarMayusculas() {
        UUID id = UUID.randomUUID();
        when(donantes.obtenerPersonas()).thenReturn(List.of(
                new DonantePersonaDTO(UUID.randomUUID(), "PERSONA", "Otra", "Persona", new Date(), "111", new MedioContactoDTO("EMAIL", "otra@correo.com"), null),
                new DonantePersonaDTO(id, "PERSONA", "Ana", "Pérez", new Date(), "123", new MedioContactoDTO("EMAIL", "Ana@Correo.com"), null)));
        loguear("ana@correo.com", "DONANTE");

        UsuarioActualDTO u = servicio.actual();

        assertEquals(id.toString(), u.id());
        assertEquals("Ana Pérez", u.nombre());
        assertEquals("AP", u.iniciales());
        assertEquals("DONANTE", u.rol());
        assertEquals("/donante", u.rutaBase());
    }

    @Test
    void entidadSeVinculaPorUnoDeSusMails() {
        when(donantes.obtenerEntidadesBeneficiarias()).thenReturn(List.of(
                new EntidadBeneficiariaDTO(7L, "Hogar Esperanza", new EntidadBeneficiariaCreateDTO.ValorDTO("1155"),
                        List.of(new EntidadBeneficiariaCreateDTO.ValorDTO("info@hogar.org"),
                                new EntidadBeneficiariaCreateDTO.ValorDTO("contacto@hogar.org")), null)));
        loguear("contacto@hogar.org", "ENTIDAD");

        UsuarioActualDTO u = servicio.actual();

        assertEquals("7", u.id());
        assertEquals("Hogar Esperanza", u.nombre());
        assertEquals("BENEFICIARIA", u.rol());
        assertEquals("/beneficiaria", u.rutaBase());
    }

    @Test
    void usuarioSinCoincidenciaEntraSinIdYConAviso() {
        loguear("nadie@correo.com", "DONANTE");

        UsuarioActualDTO u = servicio.actual();

        assertNull(u.id());
        assertEquals("DONANTE", u.rol());
        assertTrue(u.datos().containsKey("Aviso"));
    }

    @Test
    void adminNoNecesitaPerfilEnDonantes() {
        loguear("maria.paz@donatrack.org", "ADMIN");

        UsuarioActualDTO u = servicio.actual();

        assertEquals("ADMIN", u.rol());
        assertEquals("/admin", u.rutaBase());
        assertEquals("MP", u.iniciales());
        assertNull(u.id());
        verify(donantes, times(0)).obtenerPersonas();
    }

    @Test
    void elPerfilSeGuardaEnLaSesionYNoSeConsultaEnCadaPagina() {
        loguear("ana@correo.com", "DONANTE");

        UsuarioActualDTO primero = servicio.actual();
        UsuarioActualDTO segundo = servicio.actual();

        assertNotNull(primero);
        assertSame(primero, segundo);
        verify(donantes, times(1)).obtenerPersonas();
    }
}
