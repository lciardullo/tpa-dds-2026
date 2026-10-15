package ar.edu.utn.frba.service.monitoreo.imp;

import ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.integration.traccar.PosicionTraccarRequest;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.monitoreo.Interface.UbicacionCamionRepository;
import ar.edu.utn.frba.service.monitoreo.Interface.MonitoreoCamionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Service
public class RecepcionTraccarService {
    private final CamionRepository camiones;
    private final UbicacionCamionRepository ubicaciones;
    private final MonitoreoCamionService monitoreo;

    public RecepcionTraccarService(CamionRepository camiones, UbicacionCamionRepository ubicaciones,
                                  MonitoreoCamionService monitoreo) {
        this.camiones = camiones;
        this.ubicaciones = ubicaciones;
        this.monitoreo = monitoreo;
    }

    // Serializa reintentos concurrentes en esta instancia. Solo acepta posiciones mas recientes.
    public synchronized void recibir(PosicionTraccarRequest request) {
        if (request == null || request.device() == null || request.device().uniqueId() == null
                || request.device().uniqueId().isBlank() || request.position() == null) {
            throw new BusinessException("El dispositivo y la posicion de Traccar son obligatorios");
        }
        var posicion = request.position();
        if (!Boolean.TRUE.equals(posicion.valid())) return;
        if (posicion.fixTime() == null) throw new BusinessException("La fecha GPS es obligatoria");
        var camion = camiones.findAll().stream()
                .filter(c -> c.isActivo() && request.device().uniqueId().equals(c.getIdentificadorGps()))
                .findFirst();
        // Los dispositivos sin vincular siguen disponibles en Traccar, sin exponerlos en DonaTrack.
        if (camion.isEmpty()) return;
        // BSON almacena fechas con precision de milisegundos; comparar con esa misma precision.
        LocalDateTime fecha = LocalDateTime.ofInstant(posicion.fixTime(), ZoneId.systemDefault())
                .truncatedTo(ChronoUnit.MILLIS);
        var ultima = ubicaciones.findUltimaByCamionId(camion.get().getId());
        if (ultima.isPresent() && !fecha.isAfter(ultima.get().getFechaHoraReporte())) return;
        monitoreo.registrarUbicacion(new ReporteUbicacionRequest(camion.get().getId(),
                posicion.latitude(), posicion.longitude(),
                posicion.speed() == null ? null : posicion.speed() * 1.852, fecha));
    }
}
