package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.CamionDTO;
import ar.edu.utn.frba.frontend.dto.EntregaPublicaDTO;
import ar.edu.utn.frba.frontend.dto.UbicacionCamionDTO;
import ar.edu.utn.frba.frontend.services.LandingApiService;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Datos del mapa en vivo: última ubicación reportada de cada camión y entregas del último mes.
@Service
public class AdminMapaService {

    // TODO: el depósito no es un dato del back; coordenada fija de la sede Medrano.
    private static final double DEPOSITO_LAT = -34.5997;
    private static final double DEPOSITO_LNG = -58.4325;

    private final LogisticaApiService logistica;
    private final LandingApiService landing;

    public AdminMapaService(LogisticaApiService logistica, LandingApiService landing) {
        this.logistica = logistica;
        this.landing = landing;
    }

    public record CamionPin(double lat, double lng, String patente, String actualizacion, Long camionId) {
    }

    public record Deposito(double lat, double lng) {
    }

    public record MapaDatos(Deposito deposito, List<CamionPin> camiones, List<EntregaPublicaDTO> entregas) {
    }

    public MapaDatos datos() {
        Map<Long, String> patentes = Intento.de("camiones", () -> {
            Map<Long, String> m = new HashMap<>();
            for (CamionDTO c : logistica.obtenerCamiones()) m.put(c.id(), c.patente());
            return m;
        }, Map.<Long, String>of());

        List<CamionPin> camiones = Intento.de("ubicaciones", logistica::obtenerUltimasUbicaciones,
                        List.<UbicacionCamionDTO>of()).stream()
                .filter(u -> u.latitud() != null && u.longitud() != null)
                .map(u -> new CamionPin(u.latitud(), u.longitud(),
                        patentes.getOrDefault(u.camionId(), "Camión #" + u.camionId()), haceCuanto(u.fechaHoraReporte()), u.camionId()))
                .toList();

        // El mapa solo recibe entregas cuya dirección pudo ubicarse.
        List<EntregaPublicaDTO> entregas = landing.obtenerEntregasPublicas().stream()
                .filter(e -> e.lat() != null && e.lng() != null)
                .filter(e -> "ultimo-mes".equals(e.periodo()))
                .toList();

        return new MapaDatos(new Deposito(DEPOSITO_LAT, DEPOSITO_LNG), camiones, entregas);
    }

    public String aJson(MapaDatos datos) {
        return landing.aJsonSeguro(datos);
    }

    public List<CamionPin> camionesActualizados() {
        Map<Long, String> patentes = new HashMap<>();
        for (CamionDTO camion : logistica.obtenerCamiones()) patentes.put(camion.id(), camion.patente());
        return logistica.obtenerUltimasUbicaciones().stream()
                .filter(u -> u.latitud() != null && u.longitud() != null)
                .map(u -> new CamionPin(u.latitud(), u.longitud(),
                        patentes.getOrDefault(u.camionId(), "Camión #" + u.camionId()),
                        haceCuanto(u.fechaHoraReporte()), u.camionId()))
                .toList();
    }

    private String haceCuanto(LocalDateTime fecha) {
        if (fecha == null) return "sin datos";
        long minutos = Math.max(0, Duration.between(fecha, LocalDateTime.now()).toMinutes());
        if (minutos < 60) return "hace " + minutos + " min";
        long horas = minutos / 60;
        return horas < 24 ? "hace " + horas + " h" : "hace " + (horas / 24) + " d";
    }
}
