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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.TreeSet;

// Pantallas de la persona donante. El donante es el usuario logueado (UsuarioSesionService); SecurityConfig exige el rol DONANTE.
@Controller
@RequestMapping("/donante")
public class DonantePortalController {

    private final DonantePortalService portal;
    private final LandingApiService json;

    public DonantePortalController(DonantePortalService portal, LandingApiService json) {
        this.portal = portal;
        this.json = json;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("resumen", portal.resumen());
        model.addAttribute("mision", portal.proximaMision());
        model.addAttribute("actividad", portal.actividadReciente());
        return "donante/dashboard";
    }

    @GetMapping("/donaciones")
    public String donaciones(Model model) {
        List<DonacionFila> filas = portal.misDonaciones();
        model.addAttribute("filas", filas);
        // Opciones de los filtros: solo lo que realmente aparece en la tabla.
        model.addAttribute("estados", new TreeSet<>(filas.stream().map(DonacionFila::estado).toList()));
        model.addAttribute("categorias", new TreeSet<>(filas.stream().map(DonacionFila::categoria).toList()));
        model.addAttribute("subcategorias", new TreeSet<>(filas.stream().map(DonacionFila::subcategoria).toList()));
        return "donante/donaciones";
    }

    @GetMapping("/entidades")
    public String entidades(Model model) {
        model.addAttribute("entidades", portal.entidades());
        model.addAttribute("necesidades", portal.necesidades());
        return "donante/entidades";
    }

    @GetMapping("/incentivos")
    public String incentivos(Model model) {
        model.addAttribute("vista", portal.incentivos());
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
    public String notificaciones(Model model) {
        model.addAttribute("notificaciones", portal.notificaciones());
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
