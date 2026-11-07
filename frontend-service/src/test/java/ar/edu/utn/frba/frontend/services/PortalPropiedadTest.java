package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.dto.PortalVistas.RecepcionPendiente;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class PortalPropiedadTest {
    private final UsuarioSesionService usuarios = mock(UsuarioSesionService.class);
    private final DonantesApiService donantes = mock(DonantesApiService.class);
    private final LogisticaApiService logistica = mock(LogisticaApiService.class);
    private final PortalEntregasService entregas = mock(PortalEntregasService.class);
    private final BeneficiariaPortalService portal = new BeneficiariaPortalService(usuarios, donantes,
            logistica, mock(AdminDonacionesService.class), entregas, mock(NotificacionesVistaService.class), mock(ar.edu.utn.frba.frontend.services.imagenes.ImagenesService.class));

    private NecesidadDTO necesidad(String descripcion, double cantidad, String frecuencia, Long entidadId) {
        return new NecesidadDTO(descripcion, null, cantidad, frecuencia, entidadId, null, 0.0, cantidad, 0.0, false, null, null);
    }

    private void sesionEntidad() {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Entidad", "EN", "BENEFICIARIA",
                "Entidad", "/beneficiaria", Map.of(), null, 0, "7"));
    }

    @Test void recepcionAjenaNoSeEnviaAlBackend() {
        sesionEntidad();
        when(entregas.pendientesRecepcion(any())).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> portal.confirmarRecepcion(1L, 99L));
        verifyNoInteractions(logistica);
    }

    @Test void recepcionPropiaSeConfirma() {
        sesionEntidad();
        when(entregas.pendientesRecepcion(any())).thenReturn(List.of(new RecepcionPendiente(1L, 2L,
                "Donación", "Donante", "ABC123", "Chofer", true)));
        portal.confirmarRecepcion(1L, 2L);
        verify(logistica).actualizarEntregaDelPortal(eq(1L), eq(2L),
                eq(new ActualizarEntregaDTO("CONFIRMAR_RECEPCION", null, null, null)));
    }

    @Test void necesidadUsaLaEntidadDeLaSesion() {
        sesionEntidad();
        portal.registrarNecesidad("extraordinaria", 3L, "Abrigos", 5.0, null);
        verify(donantes).crearNecesidadExtraordinaria(new NecesidadExtraordinariaCreateDTO(7L, 3L, "Abrigos", 5.0));
    }

    @Test void listaSoloNecesidadesPropiasDeAmbosTipos() {
        sesionEntidad();
        when(donantes.obtenerNecesidadesExtraordinarias()).thenReturn(List.of(
                new NecesidadDTO("Abrigos propios", null, 30.0, null, 7L, 3L, 6.0, 24.0, 20.0, false, null, null),
                necesidad("Abrigos ajenos", 5.0, null, 8L),
                necesidad("Sin entidad", 5.0, null, null)));
        when(donantes.obtenerNecesidadesRecurrentes()).thenReturn(List.of(
                necesidad("Leche propia", 10.0, "SEMANAL", 7L),
                necesidad("Leche ajena", 10.0, "SEMANAL", 8L),
                necesidad("Sin entidad", 10.0, "SEMANAL", null)));

        var necesidades = portal.necesidades();

        assertEquals(List.of("Abrigos propios", "Leche propia"),
                necesidades.stream().map(n -> n.descripcion()).toList());
        assertEquals("6", necesidades.get(0).recibida());
        assertEquals("24", necesidades.get(0).pendiente());
        assertEquals(20.0, necesidades.get(0).cobertura());
        assertEquals("Abierta", necesidades.get(0).estado());
        assertFalse(necesidades.get(0).recurrente());
        assertTrue(necesidades.get(1).recurrente());
    }

    @Test void entidadSinNecesidadesNoVeLasDeOtra() {
        sesionEntidad();
        when(donantes.obtenerNecesidadesExtraordinarias()).thenReturn(List.of(
                necesidad("Ajena", 5.0, null, 8L)));
        when(donantes.obtenerNecesidadesRecurrentes()).thenReturn(List.of(
                necesidad("Ajena recurrente", 10.0, "SEMANAL", 8L)));

        assertTrue(portal.necesidades().isEmpty());
    }

    @Test void sinEntidadVinculadaNoConsultaNecesidades() {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Entidad", "EN", "BENEFICIARIA",
                "Entidad", "/beneficiaria", Map.of(), null, 0, null));

        assertTrue(portal.necesidades().isEmpty());
        verifyNoInteractions(donantes);
    }

    @Test void sinSesionNoConsultaNecesidades() {
        assertTrue(portal.necesidades().isEmpty());
        verifyNoInteractions(donantes);
    }

    @Test void notificacionesAjenasNoSeMarcan() {
        NotificacionesApiService api = mock(NotificacionesApiService.class);
        when(api.obtenerDestinatarios()).thenReturn(List.of(new DestinatarioDTO("propio", "7", "Entidad"),
                new DestinatarioDTO("ajeno", "8", "Otra entidad")));
        when(api.obtenerPorDestinatario("propio")).thenReturn(List.of(new NotificacionDTO("n1", "Aviso", null, false)));
        new NotificacionesVistaService(api).marcarTodasComoLeidas("7");
        verify(api).marcarComoLeida("n1");
        verify(api, never()).obtenerPorDestinatario("ajeno");
    }
}
