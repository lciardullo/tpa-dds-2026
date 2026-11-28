package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonacionesMensualesDTO;
import ar.edu.utn.frba.frontend.dto.PortalVistas.MesDonaciones;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.InsigniaDTO;
import ar.edu.utn.frba.frontend.dto.MetricasDTO;
import ar.edu.utn.frba.frontend.dto.MisionDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadDTO;
import ar.edu.utn.frba.frontend.dto.PortalVistas.CamionPin;
import ar.edu.utn.frba.frontend.dto.PortalVistas.DonanteResumen;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EntidadVista;
import ar.edu.utn.frba.frontend.dto.PortalVistas.IncentivosVista;
import ar.edu.utn.frba.frontend.dto.PortalVistas.MisionVista;
import ar.edu.utn.frba.frontend.dto.PortalVistas.NecesidadVista;
import ar.edu.utn.frba.frontend.dto.PortalVistas.PasoCategoria;
import ar.edu.utn.frba.frontend.dto.PortalVistas.PuestoVista;
import ar.edu.utn.frba.frontend.dto.RankingDTO.PosicionRankingDTO;
import ar.edu.utn.frba.frontend.services.NotificacionesVistaService.NotifFila;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import ar.edu.utn.frba.frontend.services.admin.AdminRankingService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

// Datos de las pantallas del donante. El donante es el usuario logueado (UsuarioSesionService).
@Service
public class DonantePortalService {

    private static final List<String> CATEGORIAS = List.of("COLABORADOR", "SOSTENEDOR", "TRANSFORMADOR");
    private static final List<String> ETIQUETAS = List.of("Colaborador", "Sostenedor", "Transformador");
    private static final int PUESTOS_A_MOSTRAR = 10;

    private final UsuarioSesionService usuarios;
    private final IncentivosApiService incentivos;
    private final DonantesApiService donantes;
    private final AdminDonacionesService donaciones;
    private final AdminRankingService ranking;
    private final PortalEntregasService entregas;
    private final NotificacionesVistaService notificaciones;

    public DonantePortalService(UsuarioSesionService usuarios, IncentivosApiService incentivos,
                                DonantesApiService donantes, AdminDonacionesService donaciones,
                                AdminRankingService ranking, PortalEntregasService entregas,
                                NotificacionesVistaService notificaciones) {
        this.usuarios = usuarios;
        this.incentivos = incentivos;
        this.donantes = donantes;
        this.donaciones = donaciones;
        this.ranking = ranking;
        this.entregas = entregas;
        this.notificaciones = notificaciones;
    }

    // ------------------------------------------------------------ dashboard

    public DonanteResumen resumen() {
        UUID id = id();
        MetricasDTO metricas = metricas(id);
        int enCamino = id == null ? 0 : entregas.enCamino(esDelDonante(id)).size();
        return new DonanteResumen(
                metricas != null ? UsuarioSesionService.etiquetaCategoria(metricas) : null,
                metricas != null ? String.valueOf(metricas.totalDonaciones()) : "-",
                String.valueOf(enCamino),
                metricas != null ? String.valueOf(metricas.totalOrganizacionesAyudadas()) : "-",
                posicionActual(id));
    }

    // La misión en la que está trabajando ahora (la primera en progreso), o null.
    public MisionVista proximaMision() {
        return misiones(id()).stream().filter(m -> "progreso".equals(m.estado())).findFirst().orElse(null);
    }

    public List<NotifFila> actividadReciente() {
        return notificaciones.deUsuario(idTexto(), 0, 3).content();
    }

    // ------------------------------------------------------------ donaciones

    public List<DonacionFila> misDonaciones() {
        UUID id = id();
        return id == null ? List.of() : donaciones.filas(id);
    }

    public ar.edu.utn.frba.frontend.dto.Pagina<DonacionFila> misDonaciones(String estado, String categoria,
            List<String> subcategorias, int pagina) {
        UUID donante = id();
        return donante == null ? ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina)
                : donaciones.pagina(donante, "", estado, categoria, subcategorias, pagina);
    }

    public List<ar.edu.utn.frba.frontend.dto.CategoriaDTO> catalogoDonaciones() {
        return donaciones.categorias();
    }

    // ------------------------------------------------------------ entidades y necesidades

    public List<EntidadVista> entidades() {
        return Intento.de("entidades", donantes::obtenerEntidadesBeneficiarias, List.<EntidadBeneficiariaDTO>of()).stream()
                .map(e -> new EntidadVista(e.razonSocial(), detalle(e)))
                .toList();
    }

    public List<NecesidadVista> necesidades() {
        var entidades = new java.util.HashMap<Long, String>();
        for (var e : Intento.de("entidades", donantes::obtenerEntidadesBeneficiarias, List.<EntidadBeneficiariaDTO>of()))
            entidades.put(e.id(), e.razonSocial());
        List<NecesidadVista> necesidades = new ArrayList<>();
        for (NecesidadDTO n : Intento.de("necesidades extraordinarias", donantes::obtenerNecesidadesExtraordinarias, List.<NecesidadDTO>of())) {
            necesidades.add(NecesidadVista.de(n, false, entidades.getOrDefault(n.idEntidadBeneficiaria(), "Entidad beneficiaria")));
        }
        for (NecesidadDTO n : Intento.de("necesidades recurrentes", donantes::obtenerNecesidadesRecurrentes, List.<NecesidadDTO>of())) {
            necesidades.add(NecesidadVista.de(n, true, entidades.getOrDefault(n.idEntidadBeneficiaria(), "Entidad beneficiaria")));
        }
        return necesidades;
    }

    // ------------------------------------------------------------ incentivos

    public IncentivosVista incentivos() {
        UUID id = id();
        List<MisionVista> misionesActuales = misiones(id);
        MetricasDTO metricas = metricas(id);
        int actual = metricas != null && metricas.categoriaActual() != null ? CATEGORIAS.indexOf(metricas.categoriaActual()) : -1;
        List<PasoCategoria> pasos = new ArrayList<>();
        for (int i = 0; i < ETIQUETAS.size(); i++) {
            pasos.add(new PasoCategoria(ETIQUETAS.get(i), i < actual ? "done" : i == actual ? "current" : "pending"));
        }
        List<InsigniaDTO> insignias = id == null ? List.of()
                : Intento.de("insignias", () -> incentivos.obtenerInsignias(id), List.<InsigniaDTO>of());

        YearMonth ahora = YearMonth.now();
        List<PosicionRankingDTO> posiciones = ranking.posiciones(ahora);
        List<PuestoVista> puestos = posiciones == null ? List.of() : posiciones.stream()
                .limit(PUESTOS_A_MOSTRAR)
                .map(p -> new PuestoVista(p.posicion(), p.nombre(), p.misionesCumplidasEnPeriodo(),
                        id != null && id.equals(p.donanteId())))
                .toList();

        var historial = id == null ? null : Intento.de("historial de donaciones", () -> incentivos.historial(id), null);
        long maximo = historial == null ? 0 : historial.stream().mapToLong(DonacionesMensualesDTO::cantidad).max().orElse(0);
        var meses = historial == null ? List.<MesDonaciones>of() : historial.stream()
                .map(m -> new MesDonaciones(
                        YearMonth.of(m.anio(), m.mes()).format(java.time.format.DateTimeFormatter.ofPattern("MMM yy", java.util.Locale.forLanguageTag("es-AR"))),
                        m.cantidad(), maximo == 0 ? 0 : m.cantidad() * 100.0 / maximo)).toList();
        return new IncentivosVista(UsuarioSesionService.etiquetaCategoria(metricas), pasos, misionesActuales, insignias,
                ranking.etiqueta(ahora), puestos, meses, historial != null);
    }

    // ------------------------------------------------------------ mapa

    public List<EnCamino> enCamino() {
        UUID id = id();
        return id == null ? List.of() : entregas.enCamino(esDelDonante(id));
    }

    public List<EnCamino> enCaminoActualizado() {
        UUID id = id();
        return id == null ? List.of() : entregas.enCaminoActualizado(esDelDonante(id));
    }

    public List<CamionPin> pines(List<EnCamino> activas) {
        return activas.stream()
                .filter(a -> a.lat() != null && a.lng() != null)
                .map(a -> new CamionPin(a.lat(), a.lng(), a.patente(), a.actualizacion()))
                .toList();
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

    private UUID id() {
        String id = idTexto();
        try {
            return id == null ? null : UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Predicate<EntregaDTO> esDelDonante(UUID id) {
        return e -> e.donacion() != null && e.donacion().donante() != null && id.equals(e.donacion().donante().id());
    }

    private MetricasDTO metricas(UUID id) {
        return id == null ? null : Intento.de("métricas", () -> incentivos.obtenerMetricas(id), null);
    }

    private String posicionActual(UUID id) {
        List<PosicionRankingDTO> posiciones = ranking.posiciones(YearMonth.now());
        if (id == null || posiciones == null) return "—";
        return posiciones.stream().filter(p -> id.equals(p.donanteId())).findFirst()
                .map(p -> "#" + p.posicion()).orElse("—");
    }

    private List<MisionVista> misiones(UUID id) {
        if (id == null) return List.of();
        return Intento.de("misiones", () -> incentivos.obtenerMisiones(id), List.<MisionDTO>of()).stream()
                .map(m -> {
                    String estado = switch (m.estado() == null ? "" : m.estado()) {
                        case "COMPLETADA" -> "completa";
                        case "EN_PROGRESO" -> "progreso";
                        case "PERDIDA" -> "perdida";
                        default -> "bloqueada";
                    };
                    int porcentaje = m.objetivo() > 0 ? Math.min(100, m.progresoActual() * 100 / m.objetivo()) : 0;
                    return new MisionVista(m.nombre(), m.descripcion(), estado, m.progresoActual() + " / " + m.objetivo(), porcentaje,
                            Math.max(0, m.objetivo() - m.progresoActual()));
                })
                .toList();
    }

    private String detalle(EntidadBeneficiariaDTO e) {
        String direccion = e.direccion() == null ? "" : (e.direccion().calle() + " " + e.direccion().numero()
                + ", " + e.direccion().ciudad()).trim();
        String mail = e.mails() != null && !e.mails().isEmpty() ? e.mails().get(0).valor() : null;
        if (!direccion.isBlank() && mail != null) return direccion + " · " + mail;
        return direccion.isBlank() ? (mail != null ? mail : "") : direccion;
    }

}
