package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AltaEntidadAdminServiceTest {
    DonantesApiService donantes = mock(DonantesApiService.class);
    AuthDonantesApiService auth = mock(AuthDonantesApiService.class);
    AltaEntidadAdminService altas = new AltaEntidadAdminService(donantes, auth);
    AltaEntidadForm form = new AltaEntidadForm("Entidad", "ENTIDAD@example.com", "1100000000",
            "Prueba", "1", "CABA", "Buenos Aires", "ClavePrueba2026!", "ClavePrueba2026!");

    private void disponible() { when(auth.disponible(anyString())).thenReturn(true); }

    @BeforeEach void prepararRespuestaDeAlta() {
        lenient().when(donantes.crearEntidadBeneficiaria(any()))
                .thenReturn(new EntidadBeneficiariaDTO(12L, "Entidad", null, List.of(), null));
    }

    @Test void creaPerfilYCuentaConElMismoEmailNormalizado() {
        disponible();
        altas.registrar(form);
        verify(donantes).crearEntidadBeneficiaria(new EntidadBeneficiariaCreateDTO("Entidad",
                new DireccionDTO("Prueba", "1", "CABA", "Buenos Aires"),
                new EntidadBeneficiariaCreateDTO.ValorDTO("1100000000"),
                List.of(new EntidadBeneficiariaCreateDTO.ValorDTO("entidad@example.com"))));
        verify(auth).crearEntidad(any(UUID.class), eq("Entidad"), eq("entidad@example.com"), eq("ClavePrueba2026!"));
    }
    @Test void cuentaExistenteSinValidarPasswordNoCreaOtroPerfil() {
        doThrow(new IllegalArgumentException("Password incorrecta")).when(auth).validarVinculo(anyString(), anyString(), eq(true));
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verify(donantes, never()).crearEntidadBeneficiaria(any());
    }
    @Test void cuentaDonantePuedeVincularSuEntidadSinDuplicarElDonante() {
        altas.registrar(form);
        var orden = inOrder(auth, donantes);
        orden.verify(auth).validarVinculo("entidad@example.com", "ClavePrueba2026!", true);
        orden.verify(donantes).crearEntidadBeneficiaria(any());
        orden.verify(auth).crearEntidad(any(), anyString(), eq("entidad@example.com"), eq("ClavePrueba2026!"));
        orden.verify(donantes).enviarBienvenidaEntidad(12L, "entidad@example.com");
    }
    @Test void passwordInvalidaNoEscribeYNoSeConservaEnElFormulario() {
        var invalido = new AltaEntidadForm("Entidad", "entidad@example.com", "11", "Prueba", "1", "CABA", "BA", "corta", "corta");
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(invalido));
        verifyNoInteractions(auth, donantes);
        assertNull(form.sinCredenciales().password());
        assertNull(form.sinCredenciales().passwordConfirmacion());
        assertFalse(form.toString().contains(form.password()));
    }
    @Test void reintentoDeCuentaNoDuplicaLaEntidadYConservaSolicitud() {
        disponible();
        doThrow(new IllegalStateException("timeout")).doNothing().when(auth).crearEntidad(any(), anyString(), anyString(), anyString());
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verify(donantes, never()).enviarBienvenidaEntidad(anyLong(), anyString());
        altas.registrar(form);
        verify(donantes, times(1)).crearEntidadBeneficiaria(any());
        var ids = org.mockito.ArgumentCaptor.forClass(UUID.class);
        verify(auth, times(2)).crearEntidad(ids.capture(), anyString(), anyString(), anyString());
        assertEquals(ids.getAllValues().getFirst(), ids.getAllValues().getLast());
    }
    @Test void reintentoDeBienvenidaNoRepiteElAltaDeLaCuenta() {
        disponible();
        doThrow(new IllegalStateException("timeout")).doNothing().when(donantes).enviarBienvenidaEntidad(12L, "entidad@example.com");

        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        altas.registrar(form);

        verify(donantes).crearEntidadBeneficiaria(any());
        verify(auth).crearEntidad(any(), anyString(), anyString(), anyString());
        verify(donantes, times(2)).enviarBienvenidaEntidad(12L, "entidad@example.com");
    }
    @Test void respuestaDePerfilInciertaNoSeRepite() {
        disponible();
        when(donantes.crearEntidadBeneficiaria(any())).thenThrow(new IllegalStateException("timeout"));
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        assertThrows(IllegalArgumentException.class, () -> altas.registrar(form));
        verify(donantes, times(1)).crearEntidadBeneficiaria(any());
        verify(auth, never()).crearEntidad(any(), anyString(), anyString(), anyString());
    }
}
