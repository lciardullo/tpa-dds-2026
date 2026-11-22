package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.Actividad;
import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.CamionFila;
import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.Kpis;
import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.Parada;
import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.Planificacion;
import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.RutaTarjeta;
import ar.edu.utn.frba.frontend.dto.CamionDTO;
import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.RutaDTO;
import ar.edu.utn.frba.frontend.dto.UbicacionCamionDTO;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// Arma lo que muestran camiones, rutas y el dashboard a partir de logistica-service (y donantes-service).
@Service
public class AdminLogisticaService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final int DIAS_FALLIDAS = 7;
    private static final int ACTIVIDAD_RECIENTE = 3;

    private final LogisticaApiService logistica;
    private final DonantesApiService donantes;

    public AdminLogisticaService(LogisticaApiService logistica, DonantesApiService donantes) {
        this.logistica = logistica;
        this.donantes = donantes;
    }

    // ---------------------------------------------------------------- camiones

    public List<CamionFila> camiones() {
        List<CamionDTO> camiones = Intento.de("camiones", logistica::obtenerCamiones, List.<CamionDTO>of());
        var rutasEnCurso = Intento.de("rutas", logistica::obtenerRutas, List.<RutaDTO>of()).stream()
                .filter(r -> r.camion() != null && r.camion().id() != null && "EN_CURSO".equals(r.estado()))
                .collect(Collectors.toMap(r -> r.camion().id(), Function.identity(), (primera, otra) -> primera));
        Map<Long, UbicacionCamionDTO> ubicaciones = Intento.de("ubicaciones",
                () -> logistica.obtenerUltimasUbicaciones().stream()
                        .filter(u -> u.camionId() != null)
                        .collect(Collectors.toMap(UbicacionCamionDTO::camionId, Function.identity(), (a, b) -> a)),
                Map.<Long, UbicacionCamionDTO>of());

        return camiones.stream().map(c -> {
            RutaDTO rutaEnCurso = rutasEnCurso.get(c.id());
            String chofer = rutaEnCurso != null && rutaEnCurso.chofer() != null
                    ? nombre(rutaEnCurso) : "Sin asignar";
            String estado = !c.activo() ? "Inactivo" : rutaEnCurso != null ? "En ruta" : "Disponible";
            String ubicacion = ubicaciones.containsKey(c.id())
                    ? coordenada(ubicaciones.get(c.id())) : "—";
            return new CamionFila(c.id(), c.patente(), c.capacidadVolumenM3(), c.alturaM(), c.capacidadCargaKg(),
                    chofer, ubicacion, estado, (c.patente() + " " + chofer).toLowerCase(Locale.ROOT), c.identificadorGps());
        }).toList();
    }

    // ---------------------------------------------------------------- rutas

    // Rutas de hoy: las que están pendientes o en curso, más las que terminaron hoy.
    public List<RutaTarjeta> rutasDeHoy() {
        LocalDate hoy = LocalDate.now();
        return Intento.de("rutas", logistica::obtenerRutas, List.<RutaDTO>of()).stream()
                .filter(r -> !"FINALIZADA".equals(r.estado()) || terminoHoy(r, hoy)
                        || (r.entregas() != null && r.entregas().stream().anyMatch(e ->
                            "NO_RECIBIDA".equals(e.estado()) || "REPLANIFICABLE".equals(e.estado()) || "EN_REVISION".equals(e.estado()))))
                .sorted(Comparator.comparing(RutaDTO::fechaInicio, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::aTarjeta)
                .toList();
    }

    public Planificacion planificacion() {
        long pendientes = Intento.de("entregas", logistica::obtenerEntregas, List.<EntregaDTO>of()).stream()
                .filter(e -> "PENDIENTE".equals(e.estado())).count();
        long disponibles = camiones().stream().filter(c -> "Disponible".equals(c.estado())).count();
        return new Planificacion((int) pendientes, (int) disponibles);
    }

    // ---------------------------------------------------------------- dashboard

    public Kpis kpis() {
        List<RutaTarjeta> rutas = rutasDeHoy();
        long enTraslado = rutas.stream().filter(r -> "En traslado".equals(r.estado())).count();
        long listas = rutas.stream().filter(r -> "Lista para salir".equals(r.estado())).count();

        List<CamionFila> camiones = camiones();
        long disponibles = camiones.stream().filter(c -> "Disponible".equals(c.estado())).count();
        long enRuta = camiones.stream().filter(c -> "En ruta".equals(c.estado())).count();
        long inactivos = camiones.stream().filter(c -> "Inactivo".equals(c.estado())).count();

        LocalDateTime desde = LocalDateTime.now().minusDays(DIAS_FALLIDAS);
        long fallidas = Intento.de("entregas", logistica::obtenerEntregas, List.<EntregaDTO>of()).stream()
                .filter(e -> "FALLIDA".equals(e.estado()) && e.fechaEntrega() != null && e.fechaEntrega().isAfter(desde))
                .count();

        // TODO: donantes-service no expone el estado "en depósito" de cada bien; se cuenta el total registrado.
        String donaciones = Intento.de("donaciones", () -> String.valueOf(donantes.obtenerDonaciones().size()), "-");

        return new Kpis(
                donaciones,
                String.valueOf(rutas.size()),
                enTraslado + " en traslado · " + listas + " lista(s) para salir",
                disponibles + " / " + camiones.size(),
                enRuta + " en ruta · " + inactivos + " inactivo(s)",
                String.valueOf(fallidas));
    }

    // Últimas entregas con novedad (entregada o fallida), de la más reciente a la más antigua.
    public List<Actividad> actividadReciente() {
        return Intento.de("entregas", logistica::obtenerEntregas, List.<EntregaDTO>of()).stream()
                .filter(e -> e.fechaEntrega() != null && ("ENTREGADA".equals(e.estado()) || "FALLIDA".equals(e.estado())))
                .sorted(Comparator.comparing(EntregaDTO::fechaEntrega).reversed())
                .limit(ACTIVIDAD_RECIENTE)
                .map(e -> {
                    String entidad = entidadDe(e);
                    String bien = detalleDe(e).toLowerCase(Locale.ROOT);
                    return "ENTREGADA".equals(e.estado())
                            ? new Actividad("chip-route", "Entregada", entidad + " confirmó la recepción de: " + bien + ".")
                            : new Actividad("chip-alert", "Fallida", "No se pudo entregar (" + bien + ") a " + entidad + ".");
                })
                .toList();
    }

    // ---------------------------------------------------------------- helpers

    private RutaTarjeta aTarjeta(RutaDTO ruta) {
        List<EntregaDTO> entregas = ruta.entregas() != null ? ruta.entregas() : List.of();
        List<Parada> paradas = new ArrayList<>();
        boolean hayActual = false;
        int numero = 1;
        for (EntregaDTO e : entregas) {
            boolean hecha = "ENTREGADA".equals(e.estado());
            boolean actual = ("PENDIENTE".equals(e.estado()) || "EN_RUTA".equals(e.estado())) && !hayActual;
            if (actual) hayActual = true;
            paradas.add(new Parada(numero++, entidadDe(e), detalleDe(e), etiquetaEntrega(e), chipEntrega(e.estado()),
                    hecha, actual, e.id(), e.estado(), e.motivoRevision()));
        }
        String estado = switch (ruta.estado() == null ? "" : ruta.estado()) {
            case "EN_CURSO" -> "En traslado";
            case "FINALIZADA" -> "Finalizada";
            default -> "Lista para salir";
        };
        String chip = switch (estado) {
            case "En traslado" -> "chip-cargo";
            case "Finalizada" -> "chip-neutral";
            default -> "chip-route";
        };
        String patente = ruta.camion() != null ? ruta.camion().patente() : "Sin camión";
        String chofer = ruta.chofer() != null ? nombre(ruta) : "Sin asignar";
        String inicio = ruta.fechaInicio() != null ? ruta.fechaInicio().format(HORA) : "—";
        boolean enCurso = "EN_CURSO".equals(ruta.estado());
        boolean entregasActivas = entregas.stream().anyMatch(e -> "PENDIENTE".equals(e.estado()) || "EN_RUTA".equals(e.estado()));
        return new RutaTarjeta(ruta.id(), patente, chofer, inicio, entregas.size(), estado, chip, paradas,
                "PENDIENTE".equals(ruta.estado()), enCurso, enCurso && !entregasActivas,
                ruta.chofer() != null ? ruta.chofer().id() : null);
    }

    private boolean terminoHoy(RutaDTO r, LocalDate hoy) {
        LocalDateTime fin = r.fechaFin() != null ? r.fechaFin() : r.fechaInicio();
        return fin != null && fin.toLocalDate().equals(hoy);
    }

    private String nombre(RutaDTO r) {
        String apellido = r.chofer().apellido() != null ? r.chofer().apellido() : "";
        return ((r.chofer().nombre() != null ? r.chofer().nombre() : "") + " " + apellido).trim();
    }

    private String coordenada(UbicacionCamionDTO u) {
        if (u.latitud() == null || u.longitud() == null) return "—";
        return String.format(Locale.ROOT, "%.4f, %.4f", u.latitud(), u.longitud());
    }

    private String entidadDe(EntregaDTO e) {
        return e.entidadBeneficiaria() != null && e.entidadBeneficiaria().razonSocial() != null
                ? e.entidadBeneficiaria().razonSocial() : "Entidad beneficiaria";
    }

    private String detalleDe(EntregaDTO e) {
        return e.donacion() != null && e.donacion().descripcion() != null ? e.donacion().descripcion() : "Donación";
    }

    private String etiquetaEntrega(EntregaDTO e) {
        return switch (e.estado() == null ? "" : e.estado()) {
            case "ENTREGADA" -> "Entregada" + (e.fechaEntrega() != null ? " · " + e.fechaEntrega().format(HORA) : "");
            case "EN_RUTA" -> "En traslado";
            case "FALLIDA" -> "Fallida";
            case "NO_RECIBIDA" -> "No recibida";
            case "EN_REVISION" -> "En revisión";
            case "EN_DEPOSITO" -> "En depósito";
            case "REPLANIFICABLE" -> "Replanificable";
            default -> "Pendiente";
        };
    }

    private String chipEntrega(String estado) {
        return switch (estado == null ? "" : estado) {
            case "ENTREGADA" -> "chip-neutral";
            case "EN_RUTA" -> "chip-cargo";
            case "FALLIDA", "NO_RECIBIDA", "EN_REVISION" -> "chip-alert";
            case "REPLANIFICABLE" -> "chip-caution";
            default -> "chip-route";
        };
    }
}
