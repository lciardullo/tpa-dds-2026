package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionNuevaForm;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/donaciones")
public class AdminDonacionesController {

    private final AdminDonacionesService donaciones;

    public AdminDonacionesController(AdminDonacionesService donaciones) {
        this.donaciones = donaciones;
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("filas", donaciones.filasAdmin());
        } catch (RuntimeException e) {
            model.addAttribute("filas", java.util.List.of());
            model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        return "admin/donaciones";
    }

    @PostMapping("/segmentadas/{id}/ranking")
    @ResponseBody
    public ResponseEntity<?> ranking(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(donaciones.ranking(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("mensaje", ErroresApi.mensajeAsignacion(e)));
        }
    }

    @PostMapping("/segmentadas/{id}/asignar")
    public String asignar(@PathVariable Long id, @RequestParam Long entidadId, RedirectAttributes flash) {
        try {
            donaciones.asignar(id, entidadId);
            flash.addFlashAttribute("mensaje", "Donación asignada correctamente.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensajeAsignacion(e));
        }
        return "redirect:/admin/donaciones";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        cargarOpciones(model);
        return "admin/donaciones-nueva";
    }

    @PostMapping("/nueva")
    public String registrar(HttpServletRequest request, Model model, RedirectAttributes flash) {
        String error = null;
        DonacionNuevaForm form = null;
        try {
            form = donaciones.formDesde(request.getParameterMap());
            donaciones.registrar(form);
        } catch (RuntimeException e) {
            error = ErroresApi.mensaje(e, "el servicio de donantes");
        }
        if (error == null) {
            flash.addFlashAttribute("mensaje", "Donación registrada correctamente.");
            return "redirect:/admin/donaciones";
        }
        model.addAttribute("error", error);
        model.addAttribute("form", form);
        cargarOpciones(model);
        return "admin/donaciones-nueva";
    }

    private void cargarOpciones(Model model) {
        model.addAttribute("donantes", donaciones.donantesParaElegir());
        model.addAttribute("categorias", donaciones.categorias());
    }
}
