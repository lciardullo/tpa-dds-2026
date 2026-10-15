package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AltaDonanteAdminServiceTest {
    RegistroService registro;
    DonantesApiService donantes;
    AuthDonantesApiService auth;
    AltaDonanteAdminService altas;
    RegistroForm form;
    @BeforeEach void preparar() {
        registro = mock(RegistroService.class);
        donantes = mock(DonantesApiService.class);
        auth = mock(AuthDonantesApiService.class);
        altas = new AltaDonanteAdminService(registro, donantes, auth);
        form = mock(RegistroForm.class);
        when(form.email()).thenReturn("persona@example.com");
        when(form.nombre()).thenReturn("Persona");
        when(form.apellido()).thenReturn("Prueba");
        when(form.contactoPreferido()).thenReturn("EMAIL");
        when(form.password()).thenReturn("ClavePrueba2026!");
        when(form.passwordConfirmacion()).thenReturn("ClavePrueba2026!");
        when(form.sinCredenciales()).thenReturn(form);
        when(auth.disponible(anyString())).thenReturn(true);
        when(donantes.obtenerPersonas()).thenReturn(List.of());
        when(donantes.obtenerPersonasJuridicas()).thenReturn(List.of());
    }
    @Test void creaPerfilYCuenta() {
        altas.registrar(form);
        verify(registro).registrarDonante(form);
        verify(auth).crear(any(UUID.class), eq("Persona Prueba"), eq("persona@example.com"), eq("ClavePrueba2026!"));
        var orden = inOrder(auth, donantes);
        orden.verify(auth).crear(any(), anyString(), anyString(), anyString());
        orden.verify(donantes).enviarBienvenida("persona@example.com", "ClavePrueba2026!");
    }
    @Test void personaJuridicaUsaSuEmailYNombre() {
        when(form.esJuridica()).thenReturn(true);
        when(form.jEmail()).thenReturn("empresa@example.com");
        when(form.razonSocial()).thenReturn("Empresa Prueba");
        altas.registrar(form);
        verify(auth).crear(any(UUID.class), eq("Empresa Prueba"), eq("empresa@example.com"), eq("ClavePrueba2026!"));
    }
    @Test void passwordInvalidaNoEscribe() {
        when(form.passwordConfirmacion()).thenReturn("otra");
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verifyNoInteractions(registro, auth, donantes);
    }
    @Test void cuentaExistenteNoCreaPerfil() {
        when(auth.disponible(anyString())).thenReturn(false);
        doThrow(new IllegalArgumentException("Password incorrecta")).when(auth).validarVinculo(anyString(), anyString(), eq(false));
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verifyNoInteractions(registro);
    }
    @Test void entidadExistenteVinculaDonanteSinReenviarSuPasswordPorEmail() {
        when(auth.disponible(anyString())).thenReturn(false);
        altas.registrar(form);
        var orden = inOrder(auth, registro);
        orden.verify(auth).validarVinculo("persona@example.com", "ClavePrueba2026!", false);
        orden.verify(registro).registrarDonante(form);
        orden.verify(auth).crear(any(), anyString(), eq("persona@example.com"), eq("ClavePrueba2026!"));
        verify(donantes, never()).enviarBienvenida(anyString(), anyString());
    }
    @Test void dniYaRegistradoConOtroEmailNoCreaPerfilNiCuenta() {
        when(form.dni()).thenReturn("12.345.678");
        var persona = new ar.edu.utn.frba.frontend.dto.DonantePersonaDTO(UUID.randomUUID(), "PERSONA", "Ana", "Pérez", null, "12345678", null, null);
        when(donantes.obtenerPersonas()).thenReturn(List.of(persona));
        var error = assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        assertEquals("Ya existe un donante con ese DNI.", error.getMessage());
        verifyNoInteractions(registro);
        verify(auth, never()).crear(any(), anyString(), anyString(), anyString());
    }
    @Test void reintentoDeAuthNoDuplicaPerfilYConservaId() {
        doThrow(new IllegalStateException("timeout")).doNothing().when(auth)
                .crear(any(), anyString(), anyString(), anyString());
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        altas.registrar(form);
        verify(registro, times(1)).registrarDonante(form);
        var ids = org.mockito.ArgumentCaptor.forClass(UUID.class);
        verify(auth, times(2)).crear(ids.capture(), anyString(), anyString(), anyString());
        assertEquals(ids.getAllValues().get(0), ids.getAllValues().get(1));
    }
    @Test void falloDePerfilNoCreaCuentaNiRepiteEscrituraIncierta() {
        doThrow(new IllegalStateException("timeout")).when(registro).registrarDonante(form);
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verify(auth, never()).crear(any(), anyString(), anyString(), anyString());
        verify(registro, times(1)).registrarDonante(form);
    }
    @Test void rechazaTelefonoComoVinculoDeCuenta() {
        when(form.contactoPreferido()).thenReturn("TELEFONO");
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verifyNoInteractions(registro, auth, donantes);
    }

    @Test void errorEnBienvenidaPermiteReintentarConLaMismaCuentaYPassword() {
        doThrow(new IllegalStateException("Sin conexión")).doNothing().when(donantes).enviarBienvenida(anyString(), anyString());
        var error = assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        assertTrue(error.getMessage().contains("cuenta está creada"));
        altas.registrar(form);
        verify(registro, times(1)).registrarDonante(form);
        var ids = org.mockito.ArgumentCaptor.forClass(UUID.class);
        verify(auth, times(2)).crear(ids.capture(), anyString(), anyString(), eq("ClavePrueba2026!"));
        assertEquals(ids.getAllValues().get(0), ids.getAllValues().get(1));
        verify(donantes, times(2)).enviarBienvenida("persona@example.com", "ClavePrueba2026!");
    }
}
