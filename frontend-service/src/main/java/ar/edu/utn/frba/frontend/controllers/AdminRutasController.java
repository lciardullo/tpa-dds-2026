package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.SolicitudPlanificacionDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/rutas")
public class AdminRutasController {

    private final AdminLogisticaService vistas;
    private final LogisticaApiService logistica;

    public AdminRutasController(AdminLogisticaService vistas, LogisticaApiService logistica) {
        this.vistas = vistas;
        this.logistica = logistica;
    }

    @GetMapping
    public String rutas(Model model) {
        model.addAttribute("rutas", vistas.rutasDeHoy());
        model.addAttribute("planificacion", vistas.planificacion());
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
