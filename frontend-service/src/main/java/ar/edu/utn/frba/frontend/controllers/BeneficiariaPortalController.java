package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.PortalVistas.EnCamino;
import ar.edu.utn.frba.frontend.dto.PortalVistas.NecesidadVista;
import ar.edu.utn.frba.frontend.services.BeneficiariaPortalService;
import ar.edu.utn.frba.frontend.services.LandingApiService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Pantallas de la entidad beneficiaria. La entidad es el usuario logueado (UsuarioSesionService); SecurityConfig exige el rol de entidad.
@Controller
@RequestMapping("/beneficiaria")
public class BeneficiariaPortalController {

    private final BeneficiariaPortalService portal;
    private final LandingApiService json;
    private final ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas;

    public BeneficiariaPortalController(BeneficiariaPortalService portal, LandingApiService json,
            ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas) {
        this.portal = portal;
        this.json = json;
        this.fotosEntregas = fotosEntregas;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<NecesidadVista> necesidades = portal.necesidades();
        model.addAttribute("resumen", portal.resumen());
        model.addAttribute("necesidades", necesidades.stream().limit(3).toList());
        model.addAttribute("actividad", portal.actividadReciente());
        return "beneficiaria/dashboard";
    }

    @GetMapping("/necesidades")
    public String necesidades(Model model, @RequestParam(defaultValue = "0") int pagina) {
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(portal.necesidades(), pagina).mostrar(model, "necesidades");
        model.addAttribute("categorias", portal.categorias());
        return "beneficiaria/necesidades";
    }

    @PostMapping("/necesidades")
    public String registrarNecesidad(@RequestParam String tipo,
                                     @RequestParam(required = false) Long subCategoriaId,
                                     @RequestParam(required = false) String descripcion,
                                     @RequestParam(required = false) Double cantidad,
                                     @RequestParam(required = false) String frecuencia,
                                     RedirectAttributes flash) {
        try {
            portal.registrarNecesidad(tipo, subCategoriaId, descripcion, cantidad, frecuencia);
            flash.addFlashAttribute("mensaje", "Necesidad registrada correctamente.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        return "redirect:/beneficiaria/necesidades";
    }

    @PostMapping("/necesidades/{id}/eliminar")
    public String eliminarNecesidad(@PathVariable Long id, RedirectAttributes flash) {
        try {
            portal.eliminarNecesidad(id);
            flash.addFlashAttribute("mensaje", "Necesidad eliminada correctamente.");
        } catch (WebClientResponseException.NotFound e) {
            flash.addFlashAttribute("error", "No encontramos esa necesidad entre las de tu entidad.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        return "redirect:/beneficiaria/necesidades";
    }

    @GetMapping("/donaciones")
    public String donaciones(Model model, @RequestParam(defaultValue = "") String estado,
                             @RequestParam(defaultValue = "0") int pagina) {
        model.addAttribute("estados", ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService.ESTADOS);
        model.addAttribute("fotosEntregas", java.util.Map.of());
        try {
            var resultado = portal.donacionesAsignadas(estado, pagina);
            resultado.mostrar(model, "filas");
            model.addAttribute("fotosEntregas", fotosEntregas.paraSegmentos(resultado.content().stream()
                    .map(ar.edu.utn.frba.frontend.dto.PortalVistas.DonacionAsignadaFila::idSegmentada).toList()));
        } catch (RuntimeException e) {
            ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina).mostrar(model, "filas");
            model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        return "beneficiaria/donaciones";
    }

    @GetMapping("/confirmar")
    public String confirmar(Model model, @RequestParam(defaultValue = "0") int pagina) {
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(portal.pendientesRecepcion(), pagina).mostrar(model, "pendientes");
        return "beneficiaria/confirmar";
    }

    @PostMapping("/confirmar/{rutaId}/{entregaId}")
    public String confirmarRecepcion(@PathVariable Long rutaId, @PathVariable Long entregaId,
            @RequestParam(required = false) List<org.springframework.web.multipart.MultipartFile> fotos,
            @RequestParam(defaultValue = "false") boolean publicas, RedirectAttributes flash) {
        try {
            if (fotos == null || fotos.isEmpty()) portal.confirmarRecepcion(rutaId, entregaId);
            else portal.confirmarRecepcion(rutaId, entregaId, fotos, publicas);
            flash.addFlashAttribute("mensaje", "Recepción confirmada. Gracias por registrar la entrega.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/beneficiaria/confirmar";
    }

    @PostMapping("/confirmar/{rutaId}/{entregaId}/no-recibida")
    public String reportarNoRecibida(@PathVariable Long rutaId, @PathVariable Long entregaId,
                                     @RequestParam(required = false) String motivo, RedirectAttributes flash) {
        try {
            portal.reportarNoRecibida(rutaId, entregaId, motivo);
            flash.addFlashAttribute("mensaje", "Reportaste que no recibiste la donación. El caso quedó en revisión por administración.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/beneficiaria/confirmar";
    }

    @GetMapping("/mapa")
    public String mapa(Model model) {
        List<EnCamino> activas = portal.enCamino();
        model.addAttribute("activas", activas);
        model.addAttribute("pinesJson", json.aJsonSeguro(portal.pines(activas)));
        return "beneficiaria/mapa";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model, @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int pagina) {
        portal.notificaciones(pagina).mostrar(model, "notificaciones");
        return "beneficiaria/notificaciones";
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
        return "redirect:/beneficiaria/notificaciones";
    }

    @PostMapping("/entregas/{id}/fotos")
    public String fotosRecepcion(@PathVariable Long id,
            @RequestParam java.util.List<org.springframework.web.multipart.MultipartFile> fotos,
            @RequestParam(defaultValue = "false") boolean publicas, RedirectAttributes flash) {
        try {
            fotosEntregas.actualizarEntidad(id, fotos, publicas);
            flash.addFlashAttribute("mensaje", "Fotos de recepción guardadas.");
        } catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de logística")); }
        return "redirect:/beneficiaria/donaciones";
    }
}
