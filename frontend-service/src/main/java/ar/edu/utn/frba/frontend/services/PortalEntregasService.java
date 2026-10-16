package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.dto.PortalVistas.RecepcionPendiente;
import ar.edu.utn.frba.frontend.dto.RutaDTO;
import ar.edu.utn.frba.frontend.dto.UbicacionCamionDTO;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Entregas que están en camino ahora, para el mapa y la confirmación de recepción del donante y de la entidad.
@Service
public class PortalEntregasService {

    private final LogisticaApiService logistica;

    public PortalEntregasService(LogisticaApiService logistica) {
        this.logistica = logistica;
    }

    public List<RecepcionPendiente> pendientesRecepcion(Predicate<EntregaDTO> mias) {
        var resultado = new ArrayList<RecepcionPendiente>();
        var vistas = new java.util.HashSet<Long>();
        for (RutaDTO ruta : logistica.obtenerRutas().stream()
                .sorted(java.util.Comparator.comparing(RutaDTO::id).reversed()).toList()) {
            if (ruta.entregas() == null) continue;
            for (EntregaDTO entrega : ruta.entregas()) {
                boolean entregada = "ENTREGADA".equals(entrega.estado());
                boolean enRuta = "EN_CURSO".equals(ruta.estado()) && "EN_RUTA".equals(entrega.estado());
                if ((!entregada && !enRuta) || entrega.recepcionConfirmada() || !mias.test(entrega)) continue;
                if (!vistas.add(entrega.id())) continue;
                resultado.add(new RecepcionPendiente(
                        ruta.id(), entrega.id(), entrega.donacion() != null ? entrega.donacion().descripcion() : "Donación",
                        entrega.donacion() != null && entrega.donacion().donante() != null
                                ? entrega.donacion().donante().razonSocial() : "Donante anónimo",
                        ruta.camion() != null ? ruta.camion().patente() : "Camión sin identificar",
                        ruta.chofer() != null ? (ruta.chofer().nombre() + " " + ruta.chofer().apellido()).trim() : "Sin asignar",
                        entregada));
            }
        }
        return resultado;
    }

    // Entregas EN_RUTA de rutas en curso que cumplan el filtro (las del donante o las de la entidad).
    public List<EnCamino> enCamino(Predicate<EntregaDTO> mias) {
        List<RutaDTO> rutas = Intento.de("rutas", logistica::obtenerRutas, List.<RutaDTO>of());
        List<UbicacionCamionDTO> ubicaciones = Intento.de("ubicaciones",
                logistica::obtenerUltimasUbicaciones, List.<UbicacionCamionDTO>of());
        return enCamino(mias, rutas, ubicaciones);
    }

    // El refresco automatico debe informar una caida del backend, no simular que no hay entregas.
    public List<EnCamino> enCaminoActualizado(Predicate<EntregaDTO> mias) {
        return enCamino(mias, logistica.obtenerRutas(), logistica.obtenerUltimasUbicaciones());
    }

    private List<EnCamino> enCamino(Predicate<EntregaDTO> mias, List<RutaDTO> rutas,
                                  List<UbicacionCamionDTO> posiciones) {
        Map<Long, UbicacionCamionDTO> ubicaciones = posiciones.stream()
                .filter(u -> u.camionId() != null)
                .collect(Collectors.toMap(UbicacionCamionDTO::camionId, Function.identity(), (a, b) -> a));

        List<EnCamino> resultado = new ArrayList<>();
        for (RutaDTO ruta : rutas) {
            if (!"EN_CURSO".equals(ruta.estado()) || ruta.entregas() == null) continue;
            for (EntregaDTO entrega : ruta.entregas()) {
                if (!"EN_RUTA".equals(entrega.estado()) || !mias.test(entrega)) continue;
                UbicacionCamionDTO ubicacion = ruta.camion() != null ? ubicaciones.get(ruta.camion().id()) : null;
                resultado.add(new EnCamino(
                        ruta.id(), entrega.id(),
                        ruta.camion() != null ? ruta.camion().patente() : "Camión sin identificar",
                        ruta.chofer() != null ? (ruta.chofer().nombre() + " " + ruta.chofer().apellido()).trim() : "Sin asignar",
                        entrega.donacion() != null && entrega.donacion().descripcion() != null ? entrega.donacion().descripcion() : "Donación",
                        entrega.entidadBeneficiaria() != null && entrega.entidadBeneficiaria().razonSocial() != null
                                ? entrega.entidadBeneficiaria().razonSocial() : "Entidad beneficiaria",
                        entrega.donacion() != null && entrega.donacion().donante() != null
                                && entrega.donacion().donante().razonSocial() != null
                                ? entrega.donacion().donante().razonSocial() : "Donante anónimo",
                        ubicacion != null ? haceCuanto(ubicacion.fechaHoraReporte()) : "sin datos",
                        ubicacion != null ? ubicacion.latitud() : null,
                        ubicacion != null ? ubicacion.longitud() : null));
            }
        }
        return resultado;
    }

    // Todas las entregas que cumplan el filtro, en cualquier estado.
    public List<EntregaDTO> entregas(Predicate<EntregaDTO> mias) {
        return Intento.de("entregas", logistica::obtenerEntregas, List.<EntregaDTO>of()).stream().filter(mias).toList();
    }

    private String haceCuanto(LocalDateTime fecha) {
        if (fecha == null) return "sin datos";
        long minutos = Math.max(0, Duration.between(fecha, LocalDateTime.now()).toMinutes());
        if (minutos < 60) return "hace " + minutos + " min";
        long horas = minutos / 60;
        return horas < 24 ? "hace " + horas + " h" : "hace " + (horas / 24) + " d";
    }
}
