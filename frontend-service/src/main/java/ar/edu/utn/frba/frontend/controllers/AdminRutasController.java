package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.SolicitudPlanificacionDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
import ar.edu.utn.frba.frontend.services.admin.AdminEntregasService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/rutas")
public class AdminRutasController {

    private final AdminLogisticaService vistas;
    private final LogisticaApiService logistica;
    private final AdminEntregasService entregas;

    public AdminRutasController(AdminLogisticaService vistas, LogisticaApiService logistica, AdminEntregasService entregas) {
        this.vistas = vistas;
        this.logistica = logistica;
        this.entregas = entregas;
    }

    @GetMapping
    public String rutas(Model model, @RequestParam(defaultValue = "0") int pagina) {
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(vistas.rutasDeHoy(), pagina).mostrar(model, "rutas");
        model.addAttribute("planificacion", vistas.planificacion());
        model.addAttribute("choferes", ar.edu.utn.frba.frontend.services.internal.Intento.de("choferes",
                () -> logistica.obtenerChoferes().stream().filter(c -> c.activo()).toList(), java.util.List.of()));
        return "admin/rutas";
    }

    @PostMapping("/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            logistica.iniciarRuta(id);
            flash.addFlashAttribute("mensaje", "Ruta iniciada. Las entregas pasaron a estar en traslado.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/admin/rutas";
    }

    @PostMapping("/{id}/chofer")
    public String chofer(@PathVariable Long id, @RequestParam Long choferId, RedirectAttributes flash) {
        try {
            logistica.asignarChofer(id, choferId);
            flash.addFlashAttribute("mensaje", "Chofer asignado a la ruta.");
        } catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de logística")); }
        return "redirect:/admin/rutas";
    }

    @PostMapping("/{rutaId}/entregas/{entregaId}")
    public String entrega(@PathVariable Long rutaId, @PathVariable Long entregaId, @RequestParam String accion,
                          @RequestParam(required = false) String motivo, @RequestParam(required = false) Boolean replanificable,
                          @RequestParam(defaultValue = "false") boolean regresoDeposito,
                          @RequestParam(required = false) java.util.List<org.springframework.web.multipart.MultipartFile> fotos,
                          @RequestParam(defaultValue = "false") boolean publicas, RedirectAttributes flash) {
        try {
            entregas.registrar(rutaId, entregaId, accion, motivo, replanificable, regresoDeposito, fotos, publicas);
            flash.addFlashAttribute("mensaje", "Novedad de entrega registrada. El sistema procesará las notificaciones correspondientes.");
        } catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de logística")); }
        return "redirect:/admin/rutas";
    }

    @PostMapping("/{id}/finalizar")
    public String finalizar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            logistica.finalizarRuta(id);
            flash.addFlashAttribute("mensaje", "Ruta finalizada correctamente.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/admin/rutas";
    }

    // El planificador es un componente externo: logística responde 202 y las rutas llegan después por callback.
    // Por eso no se muestra "rutas generadas" sino el resultado de haber enviado la solicitud.
    @PostMapping("/planificar")
    public String planificar(RedirectAttributes flash) {
        try {
            SolicitudPlanificacionDTO solicitud = logistica.solicitarPlanificacion();
            int lotes = solicitud != null && solicitud.requestIds() != null ? solicitud.requestIds().size() : 0;
            flash.addFlashAttribute("solicitudLotes", lotes);
            flash.addFlashAttribute("solicitudMotivo", solicitud != null ? solicitud.motivo() : null);
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/admin/rutas#panel-manana";
    }
}
