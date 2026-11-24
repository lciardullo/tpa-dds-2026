package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.ActualizarEntregaDTO;
import ar.edu.utn.frba.frontend.dto.CategoriaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionDTO;
import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadExtraordinariaCreateDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadRecurrenteCreateDTO;
import ar.edu.utn.frba.frontend.dto.PortalVistas.CamionPin;
import ar.edu.utn.frba.frontend.dto.PortalVistas.DonacionAsignadaFila;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.dto.PortalVistas.NecesidadVista;
import ar.edu.utn.frba.frontend.dto.PortalVistas.RecepcionPendiente;
import ar.edu.utn.frba.frontend.services.NotificacionesVistaService.NotifFila;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

// Datos y acciones de las pantallas de la entidad beneficiaria. La entidad es el usuario logueado (UsuarioSesionService).
@Service
public class BeneficiariaPortalService {

    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    private final UsuarioSesionService usuarios;
    private final DonantesApiService donantes;
    private final LogisticaApiService logistica;
    private final AdminDonacionesService donaciones;
    private final PortalEntregasService entregas;
    private final NotificacionesVistaService notificaciones;
    private final ar.edu.utn.frba.frontend.services.imagenes.ImagenesService imagenes;

    public BeneficiariaPortalService(UsuarioSesionService usuarios, DonantesApiService donantes,
                                     LogisticaApiService logistica, AdminDonacionesService donaciones,
                                     PortalEntregasService entregas, NotificacionesVistaService notificaciones,
                                     ar.edu.utn.frba.frontend.services.imagenes.ImagenesService imagenes) {
        this.usuarios = usuarios;
        this.donantes = donantes;
        this.logistica = logistica;
        this.donaciones = donaciones;
        this.entregas = entregas;
        this.notificaciones = notificaciones;
        this.imagenes = imagenes;
    }

    public record Resumen(String asignadas, String enCamino, String entregadas, String porConfirmar) {
    }

    // ------------------------------------------------------------ dashboard

    public Resumen resumen() {
        Long id = id();
        if (id == null) return new Resumen("-", "-", "-", "-");
        int asignadas = asignadas(id).size();
        int enCamino = entregas.enCamino(esDeLaEntidad(id)).size();
        long entregadas = entregas.entregas(esDeLaEntidad(id)).stream().filter(e -> "ENTREGADA".equals(e.estado())).count();
        int porConfirmar = entregas.pendientesRecepcion(esDeLaEntidad(id)).size();
        return new Resumen(String.valueOf(asignadas), String.valueOf(enCamino), String.valueOf(entregadas), String.valueOf(porConfirmar));
    }

    public List<NotifFila> actividadReciente() {
        return notificaciones.deUsuario(idTexto(), 0, 3).content();
    }

    // ------------------------------------------------------------ necesidades

    public List<NecesidadVista> necesidades() {
        Long id = id();
        if (id == null) return List.of();
        List<NecesidadVista> lista = new ArrayList<>();
        for (NecesidadDTO n : Intento.de("necesidades extraordinarias", donantes::obtenerNecesidadesExtraordinarias, List.<NecesidadDTO>of())) {
            if (id.equals(n.idEntidadBeneficiaria())) lista.add(aVista(n, false));
        }
        for (NecesidadDTO n : Intento.de("necesidades recurrentes", donantes::obtenerNecesidadesRecurrentes, List.<NecesidadDTO>of())) {
            if (id.equals(n.idEntidadBeneficiaria())) lista.add(aVista(n, true));
        }
        return lista;
    }

    public List<CategoriaDTO> categorias() {
        return donaciones.categorias();
    }

    // Lanza IllegalArgumentException (mensaje apto para mostrar) si falta algo.
    public void registrarNecesidad(String tipo, Long subCategoriaId, String descripcion, Double cantidad, String frecuencia) {
        Long id = id();
        if (id == null) {
            throw new IllegalArgumentException("No pudimos identificar a la entidad. Intentá de nuevo en unos minutos.");
        }
        if (subCategoriaId == null) throw new IllegalArgumentException("Elegí una categoría y subcategoría.");
        if (cantidad == null || !Double.isFinite(cantidad) || cantidad <= 0) throw new IllegalArgumentException("La cantidad necesaria debe ser mayor a cero.");
        if (!List.of("recurrente", "extraordinaria").contains(tipo == null ? "" : tipo))
            throw new IllegalArgumentException("Elegí un tipo de necesidad válido.");
        if (descripcion == null || descripcion.isBlank()) throw new IllegalArgumentException("Falta completar la descripción.");

        if ("recurrente".equals(tipo)) {
            if (frecuencia == null || frecuencia.isBlank()) throw new IllegalArgumentException("Elegí la frecuencia de la necesidad recurrente.");
            donantes.crearNecesidadRecurrente(new NecesidadRecurrenteCreateDTO(id, subCategoriaId, descripcion.trim(), cantidad, frecuencia));
        } else {
            donantes.crearNecesidadExtraordinaria(new NecesidadExtraordinariaCreateDTO(id, subCategoriaId, descripcion.trim(), cantidad));
        }
    }

    public void eliminarNecesidad(Long necesidadId) {
        Long entidadId = id();
        if (entidadId == null) {
            throw new IllegalArgumentException("No pudimos identificar a la entidad. Intentá de nuevo en unos minutos.");
        }
        donantes.eliminarNecesidad(entidadId, necesidadId);
    }

    // ------------------------------------------------------------ donaciones asignadas

    // Las donaciones asignadas a la entidad (donantes-service), con el estado de la entrega si ya está en logística.
    public List<DonacionAsignadaFila> donacionesAsignadas() {
        Long id = id();
        if (id == null) return List.of();
        List<DonacionAsignadaDTO> asignadas = asignadas(id);
        List<EntregaDTO> misEntregas = entregas.entregas(esDeLaEntidad(id));
        Map<UUID, String> nombres = donaciones.nombresDeDonantes();
        Map<Long, UUID> donanteDeDonacion = Intento.de("donaciones", () -> {
            Map<Long, UUID> m = new HashMap<>();
            for (DonacionDTO d : donantes.obtenerDonaciones()) m.put(d.id(), d.idDonante());
            return m;
        }, Map.<Long, UUID>of());

        List<DonacionAsignadaFila> filas = new ArrayList<>();
        for (DonacionAsignadaDTO a : asignadas) {
            DonacionDTO.BienDonadoDTO bien = a.bienDonado();
            EntregaDTO entrega = misEntregas.stream()
                    .filter(e -> a.id() != null && a.id().equals(e.idDonacionSegmentada()))
                    .findFirst().orElse(null);
            String estado = entrega == null ? "Asignación realizada" : switch (entrega.estado() == null ? "" : entrega.estado()) {
                case "ENTREGADA" -> "Entregada" + (entrega.fechaEntrega() != null ? " · " + entrega.fechaEntrega().format(DIA_MES) : "");
                case "EN_RUTA" -> "En traslado";
                case "EN_REVISION" -> "En revisión";
                case "EN_DEPOSITO" -> "En depósito";
                case "REPLANIFICABLE" -> "Asignación realizada";
                case "FALLIDA", "NO_RECIBIDA" -> "Entrega fallida";
                default -> "Lista para entregar";
            };
            String chip = estado.startsWith("Entregada") ? "chip-neutral" : estado.equals("En traslado") ? "chip-cargo"
                    : estado.equals("Entrega fallida") || estado.equals("En revisión") ? "chip-alert" : "chip-route";
            String donante = nombres.getOrDefault(donanteDeDonacion.get(a.idDonacion()), "Donante anónimo");
            String categoria = bien != null && bien.subCategoria() != null && bien.subCategoria().categoria() != null
                    ? bien.subCategoria().categoria().nombre() : "—";
            String descripcion = bien != null ? bien.descripcion() : "Donación";
            String estadoFiltro = estado.startsWith("Entregada") ? "Entregada" : estado;
            filas.add(new DonacionAsignadaFila(descripcion, donante, categoria,
                    bien != null ? donaciones.cantidad(bien) : "—", estado, estadoFiltro, chip,
                    (descripcion + " " + donante).toLowerCase(Locale.ROOT), bien == null ? null : bien.fotoUrl(), a.id()));
        }
        return filas;
    }

    public ar.edu.utn.frba.frontend.dto.Pagina<DonacionAsignadaFila> donacionesAsignadas(String estado, int pagina) {
        Long entidad = id();
        if (entidad == null) return ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina);
        var resultado = donantes.donacionesPagina(null, entidad, "", AdminDonacionesService.estadoPersistido(estado),
                null, List.of(), pagina);
        var ids = resultado.content().stream().map(ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO::id).toList();
        var porId = new HashMap<Long, LogisticaApiService.EntregaSegmento>();
        for (var entrega : Intento.de("entregas de la página", () -> logistica.entregasPorSegmentos(ids),
                List.<LogisticaApiService.EntregaSegmento>of())) {
            porId.putIfAbsent(entrega.segmento(), entrega);
        }
        return resultado.map(d -> {
            var bien = d.bienDonado();
            var entrega = porId.get(d.id());
            String estadoFila = AdminDonacionesService.estadoVisible(d.estado());
            String etiqueta = "Entregada".equals(estadoFila) && entrega != null && entrega.fechaEntrega() != null
                    ? estadoFila + " · " + entrega.fechaEntrega().format(DIA_MES) : estadoFila;
            String chip = switch (estadoFila) {
                case "Entregada" -> "chip-neutral";
                case "En traslado" -> "chip-cargo";
                case "Entrega fallida", "En revisión", "Vencida" -> "chip-alert";
                default -> "chip-route";
            };
            String nombre = d.nombreDonante() == null ? "Donante anónimo" : d.nombreDonante();
            String categoria = bien.subCategoria() == null || bien.subCategoria().categoria() == null
                    ? "—" : bien.subCategoria().categoria().nombre();
            return new DonacionAsignadaFila(bien.descripcion(), nombre, categoria, donaciones.cantidad(bien),
                    etiqueta, estadoFila, chip, "", bien.fotoUrl(), d.id());
        });
    }

    // ------------------------------------------------------------ confirmar recepción / mapa

    public List<EnCamino> enCamino() {
        Long id = id();
        return id == null ? List.of() : entregas.enCamino(esDeLaEntidad(id));
    }

    public List<EnCamino> enCaminoActualizado() {
        Long id = id();
        return id == null ? List.of() : entregas.enCaminoActualizado(esDeLaEntidad(id));
    }

    public List<CamionPin> pines(List<EnCamino> activas) {
        return activas.stream()
                .filter(a -> a.lat() != null && a.lng() != null)
                .map(a -> new CamionPin(a.lat(), a.lng(), a.patente(), a.actualizacion()))
                .toList();
    }

    public void confirmarRecepcion(Long rutaId, Long entregaId) {
        confirmarRecepcion(rutaId, entregaId, List.of(), false);
    }

    public void confirmarRecepcion(Long rutaId, Long entregaId, List<org.springframework.web.multipart.MultipartFile> archivos, boolean publicas) {
        boolean pendiente = pendientesRecepcion().stream()
                .anyMatch(p -> p.rutaId().equals(rutaId) && p.entregaId().equals(entregaId));
        if (!pendiente) throw new IllegalArgumentException("No encontramos esa entrega entre las pendientes de recepción de tu entidad.");
        var lectores = new java.util.HashSet<String>(); lectores.add("BENEFICIARIA:" + id());
        var entrega = entregas.entregas(esDeLaEntidad(id())).stream().filter(e -> entregaId.equals(e.id())).findFirst().orElse(null);
        if (entrega != null && entrega.donacion() != null && entrega.donacion().donante() != null)
            lectores.add("DONANTE:" + entrega.donacion().donante().id());
        var fotos = archivos == null || archivos.stream().allMatch(org.springframework.web.multipart.MultipartFile::isEmpty)
                ? List.<String>of() : imagenes.guardarComprobantes(archivos, publicas, lectores);
        logistica.actualizarEntregaDelPortal(rutaId, entregaId, new ActualizarEntregaDTO("CONFIRMAR_RECEPCION", fotos.isEmpty() ? null : fotos.getFirst(), null, null, fotos, publicas));
    }

    public List<RecepcionPendiente> pendientesRecepcion() {
        Long id = id();
        return id == null ? List.of() : entregas.pendientesRecepcion(esDeLaEntidad(id));
    }

    public void reportarNoRecibida(Long rutaId, Long entregaId, String motivo) {
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("Contanos el motivo para poder reportarlo.");
        boolean propia = pendientesRecepcion().stream().anyMatch(p -> p.rutaId().equals(rutaId) && p.entregaId().equals(entregaId));
        if (!propia) throw new IllegalArgumentException("No encontramos esa entrega entre las pendientes de tu entidad.");
        logistica.actualizarEntregaDelPortal(rutaId, entregaId, new ActualizarEntregaDTO("NO_RECIBIDA", null, motivo.trim(), null));
    }

    // ------------------------------------------------------------ notificaciones

    public ar.edu.utn.frba.frontend.dto.Pagina<NotifFila> notificaciones(int pagina) {
        return notificaciones.deUsuario(idTexto(), pagina, ar.edu.utn.frba.frontend.dto.Pagina.TAMANIO);
    }

    public void marcarNotificacionesLeidas() {
        notificaciones.marcarTodasComoLeidas(idTexto());
    }

    // ------------------------------------------------------------ helpers

    private String idTexto() {
        var usuario = usuarios.actual();   // el de la sesión; su id se resolvió por email en UsuarioSesionService
        return usuario != null ? usuario.id() : null;
    }

    private Long id() {
        String id = idTexto();
        try {
            return id == null ? null : Long.valueOf(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Predicate<EntregaDTO> esDeLaEntidad(Long id) {
        return e -> e.entidadBeneficiaria() != null && id.equals(e.entidadBeneficiaria().id());
    }

    private List<DonacionAsignadaDTO> asignadas(Long id) {
        return donantes.obtenerDonacionesSegmentadas().stream()
                .filter(a -> id.equals(a.idEntidadBeneficiaria()))
                .map(a -> new DonacionAsignadaDTO(a.id(), a.idEntidadBeneficiaria(), a.idDonacion(), a.bienDonado()))
                .toList();
    }

    private NecesidadVista aVista(NecesidadDTO n, boolean recurrente) {
        return NecesidadVista.de(n, recurrente, "");
    }
}
