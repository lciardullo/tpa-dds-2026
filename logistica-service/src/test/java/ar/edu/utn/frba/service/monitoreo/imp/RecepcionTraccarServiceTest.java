package ar.edu.utn.frba.service.monitoreo.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.monitoreo.UbicacionCamion;
import ar.edu.utn.frba.integration.traccar.PosicionTraccarRequest;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.monitoreo.Interface.UbicacionCamionRepository;
import ar.edu.utn.frba.service.monitoreo.Interface.MonitoreoCamionService;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecepcionTraccarServiceTest {
    private final CamionRepository camiones = mock(CamionRepository.class);
    private final UbicacionCamionRepository ubicaciones = mock(UbicacionCamionRepository.class);
    private final MonitoreoCamionService monitoreo = mock(MonitoreoCamionService.class);
    private final RecepcionTraccarService servicio = new RecepcionTraccarService(camiones, ubicaciones, monitoreo);
    private final Instant fecha = Instant.parse("2026-10-15T20:00:00Z");

    private Camion camion() {
        var camion = new Camion("ABC123", 20, 3, 1000);
        camion.setId(7L);
        camion.setIdentificadorGps("celular-1");
        return camion;
    }

    private PosicionTraccarRequest reporte(boolean valido, Instant hora) {
        return new PosicionTraccarRequest(new PosicionTraccarRequest.Dispositivo("celular-1"),
                new PosicionTraccarRequest.Posicion(valido, -34.6, -58.4, 10.0, hora));
    }

    @Test void asociaElDispositivoYConvierteNudosAKilometrosPorHora() {
        when(camiones.findAll()).thenReturn(List.of(camion()));
        when(ubicaciones.findUltimaByCamionId(7L)).thenReturn(Optional.empty());
        servicio.recibir(reporte(true, fecha));
        var captor = ArgumentCaptor.forClass(ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest.class);
        verify(monitoreo).registrarUbicacion(captor.capture());
        assertEquals(7L, captor.getValue().camionId());
        assertEquals(-34.6, captor.getValue().latitud());
        assertEquals(18.52, captor.getValue().velocidadKmh(), 0.001);
        assertEquals(fecha, captor.getValue().fechaHora().atZone(ZoneId.systemDefault()).toInstant());
    }

    @Test void ignoraReintentosYReportesMasViejos() {
        when(camiones.findAll()).thenReturn(List.of(camion()));
        when(ubicaciones.findUltimaByCamionId(7L)).thenReturn(Optional.of(new UbicacionCamion(
                7L, -34.6, -58.4, 0.0, LocalDateTime.ofInstant(fecha, ZoneId.systemDefault()))));
        servicio.recibir(reporte(true, fecha));
        servicio.recibir(reporte(true, fecha.minusSeconds(30)));
        verifyNoInteractions(monitoreo);
    }

    @Test void noIncorporaDispositivosSinVinculoNiCamionesInactivos() {
        var inactivo = camion(); inactivo.darDeBaja();
        when(camiones.findAll()).thenReturn(List.of(inactivo));
        servicio.recibir(reporte(true, fecha));
        when(camiones.findAll()).thenReturn(List.of());
        servicio.recibir(reporte(true, fecha));
        verifyNoInteractions(monitoreo, ubicaciones);
    }

    @Test void ignoraGpsInvalidoYRechazaReportesIncompletos() {
        servicio.recibir(reporte(false, fecha));
        assertThrows(BusinessException.class, () -> servicio.recibir(reporte(true, null)));
        assertThrows(BusinessException.class, () -> servicio.recibir(null));
        verifyNoInteractions(camiones, ubicaciones, monitoreo);
    }

    @Test void unErrorDePersistenciaNoSeConfirmaComoExitoso() {
        when(camiones.findAll()).thenReturn(List.of(camion()));
        when(ubicaciones.findUltimaByCamionId(7L)).thenReturn(Optional.empty());
        when(monitoreo.registrarUbicacion(any())).thenThrow(new IllegalStateException("Mongo no disponible"));
        assertThrows(IllegalStateException.class, () -> servicio.recibir(reporte(true, fecha)));
    }
}
