package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class RegistroPublicoServiceTest {
    RegistroService formularios = mock(RegistroService.class);
    WebApiCallerService api = mock(WebApiCallerService.class);
    RegistroPublicoService servicio = new RegistroPublicoService(formularios, api, "http://donantes", "http://auth");
    RegistroForm form = mock(RegistroForm.class);

    @BeforeEach void preparar() {
        when(form.rol()).thenReturn("donante");
        when(form.tipoPersona()).thenReturn("fisica");
        when(form.email()).thenReturn("persona@example.com");
        when(form.contactoPreferido()).thenReturn("EMAIL");
        when(form.password()).thenReturn("ClavePrueba2026!");
        when(form.passwordConfirmacion()).thenReturn("ClavePrueba2026!");
        when(form.sinCredenciales()).thenReturn(form);
        when(api.getListInterno(anyString(), eq(DonantePersonaDTO.class))).thenReturn(List.of());
        when(api.getListInterno(anyString(), eq(DonantePersonaJuridicaDTO.class))).thenReturn(List.of());
        when(formularios.persona(form)).thenReturn(mock(DonantePersonaCreateDTO.class));
    }

    @Test void registraPersonaYCuenta() {
        servicio.registrar(form);
        verify(api).postInterno(eq("http://donantes/api/v1/donantes/personas"), any(), eq(Void.class));
        verify(api).post(eq("http://auth/api/auth/registro-donante"), any(), eq(Void.class));
    }

    @Test void registraJuridicaConSuCorreo() {
        when(form.tipoPersona()).thenReturn("juridica");
        when(form.esJuridica()).thenReturn(true);
        when(form.jEmail()).thenReturn("empresa@example.com");
        when(form.razonSocial()).thenReturn("Empresa");
        when(formularios.juridica(form)).thenReturn(mock(DonantePersonaJuridicaCreateDTO.class));
        servicio.registrar(form);
        verify(api).postInterno(eq("http://donantes/api/v1/donantes/personas-juridicas"), any(), eq(Void.class));
        verify(api).post(eq("http://auth/api/auth/registro-donante"), argThat(c ->
                c instanceof AuthDonantesApiService.Solicitud s && s.username().equals("empresa@example.com")), eq(Void.class));
    }

    @Test void reintentoDeAuthNoDuplicaPerfilYConservaSolicitud() {
        when(api.post(eq("http://auth/api/auth/registro-donante"), any(), eq(Void.class)))
                .thenThrow(new IllegalStateException("timeout")).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(form));
        servicio.registrar(form);
        verify(api, times(1)).postInterno(anyString(), any(), eq(Void.class));
        var cuentas = org.mockito.ArgumentCaptor.forClass(AuthDonantesApiService.Solicitud.class);
        verify(api, times(2)).post(eq("http://auth/api/auth/registro-donante"), cuentas.capture(), eq(Void.class));
        assertEquals(cuentas.getAllValues().get(0).solicitudId(), cuentas.getAllValues().get(1).solicitudId());
    }

    @Test void perfilInciertoNoSeVuelveACrear() {
        when(api.postInterno(anyString(), any(), eq(Void.class))).thenThrow(new IllegalStateException("timeout"));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(form));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(form));
        verify(api, times(1)).postInterno(anyString(), any(), eq(Void.class));
        verify(api, never()).post(eq("http://auth/api/auth/registro-donante"), any(), eq(Void.class));
    }

    @Test void rechazaOtrosRolesYPasswordInvalidaSinEscrituras() {
        when(form.rol()).thenReturn("beneficiaria");
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(form));
        when(form.rol()).thenReturn("donante");
        when(form.passwordConfirmacion()).thenReturn("diferente");
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(form));
        verifyNoInteractions(api);
    }
}
