package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BeneficiariaDonacionesTest {
    private final UsuarioSesionService usuarios = mock(UsuarioSesionService.class);
    private final DonantesApiService donantes = mock(DonantesApiService.class);
    private final LogisticaApiService logistica = mock(LogisticaApiService.class);
    private final BeneficiariaPortalService portal = new BeneficiariaPortalService(usuarios, donantes,
            logistica, mock(AdminDonacionesService.class), new PortalEntregasService(logistica),
            mock(NotificacionesVistaService.class), mock(ar.edu.utn.frba.frontend.services.imagenes.ImagenesService.class));

    private void preparar(List<DonacionAsignadaDTO> asignadas, List<EntregaDTO> entregas) {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Entidad", "EN", "BENEFICIARIA",
                "Entidad", "/beneficiaria", Map.of(), null, 0, "7"));
        when(donantes.obtenerDonacionesSegmentadas()).thenReturn(asignadas.stream()
                .map(a -> new DonacionSegmentadaDTO(a.id(), a.idDonacion(), null, a.bienDonado(), "Entregada", a.idEntidadBeneficiaria()))
                .toList());
        when(logistica.obtenerEntregas()).thenReturn(entregas);
    }

    private EntregaDTO entrega(Long segmento, Long entidad, String estado) {
        return new EntregaDTO(1000L, estado, LocalDateTime.of(2026, 10, 14, 12, 0),
                new EntregaDTO.EntidadEntregaDTO(entidad, "Entidad", null),
                new EntregaDTO.DonacionEntregaDTO(50L, "Donación original", null), segmento);
    }

    @Test void dosSegmentosDeUnaDonacionMuestranSusPropiosEstados() {
        preparar(List.of(new DonacionAsignadaDTO(101L, 7L, 50L, null), new DonacionAsignadaDTO(102L, 7L, 50L, null)),
                List.of(entrega(102L, 7L, "EN_RUTA"), entrega(101L, 7L, "ENTREGADA")));

        var filas = portal.donacionesAsignadas();

        assertEquals(2, filas.size());
        assertEquals("Entregada · 14/10", filas.get(0).estado());
        assertEquals("En traslado", filas.get(1).estado());
    }

    @Test void segmentoSinEntregaNoHeredaElEstadoDeOtroNiDeUnaEntregaSinSegmento() {
        preparar(List.of(new DonacionAsignadaDTO(101L, 7L, 50L, null), new DonacionAsignadaDTO(null, 7L, 50L, null)),
                List.of(entrega(102L, 7L, "ENTREGADA"), entrega(null, 7L, "EN_RUTA")));

        var filas = portal.donacionesAsignadas();

        assertTrue(filas.stream().allMatch(f -> "Asignación realizada".equals(f.estado())));
    }

    @Test void conservaElFiltroDeEntidadAunqueCoincidaElSegmento() {
        preparar(List.of(new DonacionAsignadaDTO(101L, 7L, 50L, null), new DonacionAsignadaDTO(102L, 8L, 50L, null)),
                List.of(entrega(101L, 8L, "ENTREGADA")));

        var filas = portal.donacionesAsignadas();

        assertEquals(1, filas.size());
        assertEquals("Asignación realizada", filas.getFirst().estado());
    }

    @Test void conservaHistorialAunqueLaDonacionYaNoEsteAsignada() {
        preparar(List.of(new DonacionAsignadaDTO(101L, 7L, 50L, null)), List.of(entrega(101L, 7L, "ENTREGADA")));
        assertEquals("Entregada · 14/10", portal.donacionesAsignadas().getFirst().estado());
        verify(donantes, never()).obtenerDonacionesAsignadas();
    }

    @Test void permiteConfirmarUnaEntregaDeUnaRutaFinalizadaYSoloDeSuEntidad() {
        preparar(List.of(), List.of());
        when(logistica.obtenerRutas()).thenReturn(List.of(new RutaDTO(10L, "Ruta", null, null,
                List.of(entrega(101L, 7L, "ENTREGADA"), entrega(102L, 8L, "ENTREGADA")), "FINALIZADA", null, null)));
        assertEquals(1, portal.pendientesRecepcion().size());
        portal.confirmarRecepcion(10L, 1000L);
        verify(logistica).actualizarEntregaDelPortal(eq(10L), eq(1000L), argThat(r -> "CONFIRMAR_RECEPCION".equals(r.accion())));
        assertThrows(IllegalArgumentException.class, () -> portal.confirmarRecepcion(11L, 1000L));
    }

    @Test void lasRecepcionesConfirmadasNoVuelvenAEstarPendientes() {
        preparar(List.of(), List.of());
        var original = entrega(101L, 7L, "ENTREGADA");
        var confirmada = new EntregaDTO(original.id(), original.estado(), original.fechaEntrega(), original.entidadBeneficiaria(),
                original.donacion(), original.idDonacionSegmentada(), List.of(), false, true);
        when(logistica.obtenerRutas()).thenReturn(List.of(new RutaDTO(10L, "Ruta", null, null,
                List.of(confirmada), "FINALIZADA", null, null)));
        assertTrue(portal.pendientesRecepcion().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> portal.confirmarRecepcion(10L, 1000L));
    }
}
