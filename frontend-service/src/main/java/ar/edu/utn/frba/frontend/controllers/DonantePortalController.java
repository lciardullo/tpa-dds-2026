package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.services.DonantePortalService;
import ar.edu.utn.frba.frontend.services.LandingApiService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.TreeSet;

// Pantallas de la persona donante. El donante es el usuario logueado (UsuarioSesionService); SecurityConfig exige el rol DONANTE.
@Controller
@RequestMapping("/donante")
public class DonantePortalController {

    private final DonantePortalService portal;
    private final LandingApiService json;
    private final ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas;

    public DonantePortalController(DonantePortalService portal, LandingApiService json,
            ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas) {
        this.portal = portal;
        this.json = json;
        this.fotosEntregas = fotosEntregas;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("resumen", portal.resumen());
        model.addAttribute("mision", portal.proximaMision());
        model.addAttribute("actividad", portal.actividadReciente());
        return "donante/dashboard";
    }

    @GetMapping("/donaciones")
    public String donaciones(Model model,
            @RequestParam(defaultValue = "") String estado, @RequestParam(defaultValue = "") String categoria,
            @RequestParam org.springframework.util.MultiValueMap<String, String> filtros,
            @RequestParam(defaultValue = "0") int pagina) {
        var elegidas = filtros.getOrDefault("subcategoria", List.of());
        model.addAttribute("fotosEntregas", java.util.Map.of());
        try {
            var resultado = portal.misDonaciones(estado, categoria, elegidas, pagina);
            resultado.mostrar(model, "filas");
            model.addAttribute("fotosEntregas", fotosEntregas.paraSegmentos(resultado.content().stream()
                    .map(DonacionFila::idSegmentada).toList()));
        } catch (RuntimeException e) {
            ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina).mostrar(model, "filas");
            model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        var catalogo = portal.catalogoDonaciones();
        model.addAttribute("estados", ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService.ESTADOS);
        model.addAttribute("categorias", new TreeSet<>(catalogo.stream().map(c -> c.nombre()).toList()));
        model.addAttribute("subcategorias", new TreeSet<>(catalogo.stream().filter(c -> c.subCategorias() != null)
                .flatMap(c -> c.subCategorias().stream()).map(s -> s.nombre()).toList()));
        model.addAttribute("subcategoriasElegidas", elegidas);
        return "donante/donaciones";
    }

    @GetMapping("/entidades")
    public String entidades(Model model,
            @RequestParam(defaultValue = "") String buscar, @RequestParam(defaultValue = "0") int paginaEntidades,
            @RequestParam(defaultValue = "0") int paginaNecesidades) {
        String texto = buscar.strip().toLowerCase(java.util.Locale.ROOT);
        var entidades = portal.entidades().stream()
                .filter(e -> (e.nombre() + " " + e.detalle()).toLowerCase(java.util.Locale.ROOT).contains(texto))
                .toList();
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(entidades, paginaEntidades)
                .mostrar(model, "entidades", "paginacionEntidades");
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(portal.necesidades(), paginaNecesidades)
                .mostrar(model, "necesidades", "paginacionNecesidades");
        return "donante/entidades";
    }

    @GetMapping("/incentivos")
    public String incentivos(Model model,
            @RequestParam(defaultValue = "0") int paginaMisiones, @RequestParam(defaultValue = "0") int paginaInsignias) {
        var vista = portal.incentivos();
        model.addAttribute("vista", vista);
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(vista.misiones(), paginaMisiones)
                .mostrar(model, "misiones", "paginacionMisiones");
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(vista.insignias(), paginaInsignias)
                .mostrar(model, "insignias", "paginacionInsignias");
        return "donante/incentivos";
    }

    @GetMapping("/mapa")
    public String mapa(Model model) {
        List<EnCamino> activas = portal.enCamino();
        model.addAttribute("activas", activas);
        model.addAttribute("pinesJson", json.aJsonSeguro(portal.pines(activas)));
        return "donante/mapa";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model, @RequestParam(defaultValue = "0") int pagina) {
        portal.notificaciones(pagina).mostrar(model, "notificaciones");
        return "donante/notificaciones";
    }

    @GetMapping("/mapa/ubicaciones")
    @org.springframework.web.bind.annotation.ResponseBody
    public org.springframework.http.ResponseEntity<List<EnCamino>> ubicaciones() {
        return org.springframework.http.ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore()).body(portal.enCaminoActualizado());
    }

    @PostMapping("/notificaciones/leer-todas")
    public String leerTodas(RedirectAttributes flash) {
        try {
            portal.marcarNotificacionesLeidas();
            flash.addFlashAttribute("mensaje", "Todas las notificaciones se marcaron como leídas.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de notificaciones"));
        }
        return "redirect:/donante/notificaciones";
    }
}
