package ar.edu.utn.frba.frontend.services;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static ar.edu.utn.frba.frontend.services.CsvDonantesReaderTest.*;

class ImportacionCsvServiceTest {
    @Test void preservesOriginalContextAcrossBatchesAndPausedRetries() {
        respuestas(false);
        var parent = io.opentelemetry.api.trace.Span.wrap(io.opentelemetry.api.trace.SpanContext.create(
            "0123456789abcdef0123456789abcdef", "0123456789abcdef",
            io.opentelemetry.api.trace.TraceFlags.getSampled(), io.opentelemetry.api.trace.TraceState.getDefault()));
        ImportacionCsvService.Estado job;
        try (var scope = parent.makeCurrent()) { job = servicio.iniciar(archivo(csv(501))); }
        String captured = servicio.observationTraceParent();
        assertTrue(captured.contains(parent.getSpanContext().getTraceId()));
        servicio.procesar(job.id());
        assertEquals(captured, servicio.observationTraceParent());
        servicio.procesar(job.id());
        assertEquals(captured, servicio.observationTraceParent());
        assertTrue(servicio.estado().finalizada());
    }
    final DonantesApiService donantes = mock(DonantesApiService.class);
    final AuthDonantesApiService auth = mock(AuthDonantesApiService.class);
    final ImportacionCsvService servicio = new ImportacionCsvService(new CsvDonantesReader(), donantes, auth);
    private void respuestas(boolean nuevas) {
        when(auth.validarImportacionLote(anyList())).thenReturn(Map.of());
        when(donantes.importarLote(anyList())).thenAnswer(i -> ((List<DonantesApiService.ImportacionFila>) i.getArgument(0)).stream().map(f -> new DonantesApiService.ImportacionLoteResultado(f.email(), UUID.randomUUID(), nuevas, null)).toList());
        when(auth.importarLote(anyList())).thenAnswer(i -> ((List<AuthDonantesApiService.Solicitud>) i.getArgument(0)).stream().map(s -> new AuthDonantesApiService.ImportacionFilaResultado(s.solicitudId(), nuevas, null)).toList());
    }
    private String csv(int cantidad) {
        var csv = new StringBuilder(HEADER);
        for (int i=0; i<cantidad; i++) csv.append("HUMANA,DNI,").append(i).append(",Ana,p").append(i).append("@ejemplo.com,\n");
        return csv.toString();
    }
    @Test void diezMilFilasUsanVeinteLotesEnVezDeTreintaMilLlamadas() {
        respuestas(true); var estado = servicio.iniciar(archivo(csv(10000)));
        for (int i=0; i<20; i++) estado = servicio.procesar(estado.id());
        assertTrue(estado.finalizada()); assertEquals(10000, estado.creados()); assertEquals(10000, estado.cuentasCreadas());
        assertEquals(10001, servicio.credenciales(estado.id()).lines().count());
        verify(donantes, times(20)).importarLote(anyList()); verify(auth, times(20)).validarImportacionLote(anyList()); verify(auth, times(20)).importarLote(anyList());
        verify(donantes, times(5)).enviarBienvenida(anyString(), anyString()); verify(donantes, never()).importarDonante(any());
    }
    @Test void respuestaPerdidaEnAuthConservaIdsYPasswordsYNoRepitePerfiles() {
        respuestas(true);
        when(auth.importarLote(anyList())).thenThrow(new IllegalStateException("Respuesta perdida")).thenAnswer(i -> ((List<AuthDonantesApiService.Solicitud>) i.getArgument(0)).stream().map(s -> new AuthDonantesApiService.ImportacionFilaResultado(s.solicitudId(), true, null)).toList());
        var estado = servicio.iniciar(archivo(csv(27)));
        estado = servicio.procesar(estado.id()); assertNotNull(estado.pausa()); assertEquals(0, estado.procesadas());
        estado = servicio.procesar(estado.id()); assertTrue(estado.finalizada()); assertEquals(27, estado.creados());
        verify(donantes, times(1)).importarLote(anyList());
        var captor = ArgumentCaptor.forClass(List.class); verify(auth, times(2)).importarLote(captor.capture()); assertEquals(captor.getAllValues().get(0), captor.getAllValues().get(1));
    }
    @Test void rechazosDeAuthYFilasInvalidasNoLleganAlBackend() {
        respuestas(false); when(auth.validarImportacionLote(anyList())).thenReturn(Map.of("p0@ejemplo.com", "Cuenta incompatible"));
        var estado = servicio.iniciar(archivo(csv(2) + "HUMANA,DNI,124,Otra,mal,\n")); estado = servicio.procesar(estado.id());
        assertTrue(estado.finalizada()); assertEquals(1, estado.actualizados()); assertEquals(2, estado.fallidas()); assertEquals(0, estado.cuentasCreadas());
        verify(donantes).importarLote(argThat(f -> f.size()==1 && f.getFirst().email().equals("p1@ejemplo.com")));
    }
    @Test void bienvenidaPendienteSeReintentaSinDuplicarCuentasNiCredenciales() {
        respuestas(true); doThrow(new IllegalStateException("Sin conexion")).doNothing().when(donantes).enviarBienvenida(anyString(), anyString());
        var estado = servicio.iniciar(archivo(csv(1))); estado = servicio.procesar(estado.id()); assertNotNull(estado.pausa());
        estado = servicio.procesar(estado.id()); assertTrue(estado.finalizada()); assertEquals(1, estado.cuentasCreadas());
        verify(donantes, times(1)).importarLote(anyList()); verify(auth, times(1)).importarLote(anyList());
        var claves = ArgumentCaptor.forClass(String.class); verify(donantes, times(2)).enviarBienvenida(anyString(), claves.capture()); assertEquals(claves.getAllValues().get(0), claves.getAllValues().get(1));
    }
    @Test void respuestaIncompletaNoMarcaFilasComoImportadas() {
        respuestas(true); when(auth.importarLote(anyList())).thenReturn(List.of());
        var estado = servicio.iniciar(archivo(csv(3))); estado = servicio.procesar(estado.id()); assertNotNull(estado.pausa()); assertEquals(0, estado.procesadas());
    }
    @Test void otraSesionNoPuedeProcesarNiDescargarElTrabajo() {
        var estado = servicio.iniciar(archivo(csv(1))); assertThrows(IllegalArgumentException.class, () -> servicio.credenciales(UUID.randomUUID()));
        var otra = new ImportacionCsvService(new CsvDonantesReader(), donantes, auth); assertThrows(IllegalArgumentException.class, () -> otra.procesar(estado.id())); verifyNoInteractions(donantes, auth);
    }
}
