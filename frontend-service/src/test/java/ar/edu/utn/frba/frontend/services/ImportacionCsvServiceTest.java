package ar.edu.utn.frba.frontend.services;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static ar.edu.utn.frba.frontend.services.CsvDonantesReaderTest.*;

class ImportacionCsvServiceTest {
    final DonantesApiService donantes = mock(DonantesApiService.class);
    final AuthDonantesApiService auth = mock(AuthDonantesApiService.class);
    final ImportacionCsvService servicio = new ImportacionCsvService(new CsvDonantesReader(), donantes, auth);
    @Test void procesaEnLotesYDescargaSoloCredencialesNuevas() {
        StringBuilder csv = new StringBuilder(HEADER);
        for (int i = 0; i < 27; i++) csv.append("HUMANA,DNI,").append(i).append(",Ana,p").append(i).append("@ejemplo.com,\n");
        when(donantes.importarDonante(any())).thenReturn(new DonantesApiService.ImportacionResultado(UUID.randomUUID(), true));
        when(auth.importar(any(), anyString(), anyString(), anyString())).thenReturn(true);
        var estado = servicio.iniciar(archivo(csv.toString()));
        estado = servicio.procesar(estado.id());
        assertEquals(25, estado.procesadas()); assertFalse(estado.finalizada());
        estado = servicio.procesar(estado.id());
        assertEquals(27, estado.creados()); assertEquals(27, estado.cuentasCreadas()); assertTrue(estado.finalizada());
        assertEquals(28, servicio.credenciales(estado.id()).lines().count());
        verify(donantes, times(27)).importarDonante(any());
        verify(donantes, times(5)).enviarBienvenida(anyString(), anyString());
        for (int i = 0; i < 5; i++) verify(donantes).enviarBienvenida(eq("p" + i + "@ejemplo.com"), anyString());
        assertEquals(27, servicio.procesar(estado.id()).procesadas());
    }
    @Test void recuperaCuentaPendienteSinDuplicarPerfilNiCambiarSecreto() {
        when(donantes.importarDonante(any())).thenReturn(new DonantesApiService.ImportacionResultado(UUID.randomUUID(), true));
        when(auth.importar(any(), anyString(), anyString(), anyString())).thenThrow(new IllegalStateException("respuesta perdida")).thenReturn(true);
        var estado = servicio.iniciar(archivo(HEADER + "HUMANA,DNI,123,Ana,ana@example.com,\n"));
        estado = servicio.procesar(estado.id());
        assertEquals(0, estado.procesadas()); assertNotNull(estado.pausa());
        estado = servicio.procesar(estado.id());
        assertTrue(estado.finalizada()); assertEquals(1, estado.creados());
        verify(donantes, times(1)).importarDonante(any());
        var ids = ArgumentCaptor.forClass(UUID.class);
        var passwords = ArgumentCaptor.forClass(String.class);
        verify(auth, times(2)).importar(ids.capture(), anyString(), anyString(), passwords.capture());
        assertEquals(ids.getAllValues().get(0), ids.getAllValues().get(1));
        String password = passwords.getAllValues().getFirst();
        assertEquals(password, passwords.getAllValues().get(1)); assertEquals(27, password.length());
        assertTrue(servicio.credenciales(estado.id()).contains(password));
        assertFalse(estado.toString().contains(password));
    }
    @Test void noGeneraCredencialesParaCuentaExistenteYSalteaFilaInvalida() {
        when(donantes.importarDonante(any())).thenReturn(new DonantesApiService.ImportacionResultado(UUID.randomUUID(), false));
        var estado = servicio.iniciar(archivo(HEADER + "HUMANA,DNI,123,Ana,ana@example.com,\nHUMANA,DNI,124,Otra,mal,\n"));
        estado = servicio.procesar(estado.id());
        assertEquals(1, estado.actualizados()); assertEquals(1, estado.fallidas()); assertEquals(0, estado.cuentasCreadas());
        verify(donantes, times(1)).importarDonante(any());
        assertEquals(1, servicio.credenciales(estado.id()).lines().count());
    }
    @Test void protegeTrabajoYCredencialesDeOtraSesion() {
        var estado = servicio.iniciar(archivo(HEADER + "HUMANA,DNI,123,Ana,ana@example.com,\n"));
        assertThrows(IllegalArgumentException.class, () -> servicio.credenciales(UUID.randomUUID()));
        var otraSesion = new ImportacionCsvService(new CsvDonantesReader(), donantes, auth);
        assertThrows(IllegalArgumentException.class, () -> otraSesion.procesar(estado.id()));
        assertThrows(IllegalArgumentException.class, () -> servicio.iniciar(archivo(HEADER)));
        verifyNoInteractions(donantes, auth);
    }

    @Test void bienvenidaPendienteConservaCredencialesYReanudaSinDuplicarlas() {
        when(donantes.importarDonante(any())).thenReturn(new DonantesApiService.ImportacionResultado(UUID.randomUUID(), true));
        when(auth.importar(any(), anyString(), anyString(), anyString())).thenReturn(true);
        doThrow(new IllegalStateException("Sin conexión")).doNothing().when(donantes).enviarBienvenida(anyString(), anyString());
        var estado = servicio.iniciar(archivo(HEADER + "HUMANA,DNI,123,Ana,ana@example.com,\n"));
        estado = servicio.procesar(estado.id());
        assertNotNull(estado.pausa()); assertEquals(0, estado.procesadas());
        estado = servicio.procesar(estado.id());
        assertTrue(estado.finalizada()); assertEquals(1, estado.cuentasCreadas());
        verify(donantes, times(1)).importarDonante(any());
        var claves = ArgumentCaptor.forClass(String.class);
        verify(donantes, times(2)).enviarBienvenida(eq("ana@example.com"), claves.capture());
        assertEquals(claves.getAllValues().get(0), claves.getAllValues().get(1));
        assertEquals(2, servicio.credenciales(estado.id()).lines().count());
    }
}
