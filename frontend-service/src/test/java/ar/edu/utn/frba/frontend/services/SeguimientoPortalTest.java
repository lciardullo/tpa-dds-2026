package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import ar.edu.utn.frba.frontend.services.admin.AdminRankingService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SeguimientoPortalTest {
    private final LogisticaApiService logistica = mock(LogisticaApiService.class);
    private final UsuarioSesionService usuarios = mock(UsuarioSesionService.class);
    private final PortalEntregasService entregas = new PortalEntregasService(logistica);
    private final UUID donante = UUID.randomUUID();
    private final UUID otro = UUID.randomUUID();

    private EntregaDTO entrega(long id, String estado, UUID donanteId, long entidadId) {
        return new EntregaDTO(id, estado, null, new EntregaDTO.EntidadEntregaDTO(entidadId, "Entidad", null),
                new EntregaDTO.DonacionEntregaDTO(id, "Abrigos", new EntregaDTO.DonanteEntregaDTO(donanteId, "Donante")), id);
    }

    private void datos() {
        when(logistica.obtenerRutas()).thenReturn(List.of(
                new RutaDTO(1L, "Activa", new CamionDTO(3L, "ABC123", 20, 3, 1000, true), null,
                        List.of(entrega(10, "EN_RUTA", donante, 7), entrega(11, "EN_RUTA", otro, 8),
                                entrega(12, "ENTREGADA", donante, 7)), "EN_CURSO", null, null),
                new RutaDTO(2L, "Finalizada", new CamionDTO(4L, "DEF456", 20, 3, 1000, true), null,
                        List.of(entrega(13, "EN_RUTA", donante, 7)), "FINALIZADA", null, null)));
        when(logistica.obtenerUltimasUbicaciones()).thenReturn(List.of(
                new UbicacionCamionDTO(1L, 3L, -34.6, -58.4, 10.0, LocalDateTime.now()),
                new UbicacionCamionDTO(2L, 4L, 0.0, 0.0, 0.0, LocalDateTime.now())));
    }

    private void sesion(String id) {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Usuario", "U", "ROL", "Rol", "/", Map.of(), null, 0, id));
    }

    @Test void donanteSoloVeSusEntregasActivasConLasCoordenadasDelCamion() {
        datos(); sesion(donante.toString());
        var portal = new DonantePortalService(usuarios, mock(IncentivosApiService.class), mock(DonantesApiService.class),
                mock(AdminDonacionesService.class), mock(AdminRankingService.class), entregas, mock(NotificacionesVistaService.class));
        var resultado = portal.enCaminoActualizado();
        assertEquals(List.of(10L), resultado.stream().map(a -> a.entregaId()).toList());
        assertEquals(-34.6, resultado.getFirst().lat());
        assertEquals("ABC123", resultado.getFirst().patente());
    }

    @Test void entidadSoloVeLoQueVaHaciaElla() {
        datos(); sesion("8");
        var resultado = entidad().enCaminoActualizado();
        assertEquals(List.of(11L), resultado.stream().map(a -> a.entregaId()).toList());
    }

    @Test void sinPerfilNoSeConsultaLaFlota() {
        sesion(null);
        assertTrue(entidad().enCaminoActualizado().isEmpty());
        verifyNoInteractions(logistica);
    }

    @Test void unaCaidaDeLogisticaNoSeConfundeConAusenciaDeEntregas() {
        sesion("7");
        when(logistica.obtenerRutas()).thenThrow(new IllegalStateException("Sin conexión"));
        assertThrows(IllegalStateException.class, () -> entidad().enCaminoActualizado());
    }

    private BeneficiariaPortalService entidad() {
        return new BeneficiariaPortalService(usuarios, mock(DonantesApiService.class), logistica,
                mock(AdminDonacionesService.class), entregas, mock(NotificacionesVistaService.class),
                mock(ar.edu.utn.frba.frontend.services.imagenes.ImagenesService.class));
    }
}
