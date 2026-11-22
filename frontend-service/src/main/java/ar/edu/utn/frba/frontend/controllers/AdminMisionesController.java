package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.AdminMisionForm;
import ar.edu.utn.frba.frontend.services.admin.AdminMisionesService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/misiones")
public class AdminMisionesController {
    private final AdminMisionesService misiones;
    public AdminMisionesController(AdminMisionesService misiones) { this.misiones = misiones; }

    @GetMapping
    public String listar(Model model, @RequestParam(defaultValue = "0") int pagina) {
        try { ar.edu.utn.frba.frontend.dto.Pagina.deLista(misiones.listar(), pagina).mostrar(model, "misiones"); }
        catch (RuntimeException e) { model.addAttribute("misiones", java.util.List.of()); model.addAttribute("error", error(e)); }
        return "admin/misiones";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", AdminMisionForm.nueva());
        return formulario(model);
    }

    @PostMapping
    public String crear(@ModelAttribute("form") AdminMisionForm form, BindingResult binding,
                        @RequestParam(required = false) MultipartFile foto, Model model, RedirectAttributes flash) {
        try {
            if (binding.hasErrors()) throw new IllegalArgumentException("Revisá el objetivo y el orden: deben ser números enteros mayores que cero.");
            misiones.crear(form, foto);
            flash.addFlashAttribute("mensaje", "Misión creada correctamente.");
            return "redirect:/admin/misiones";
        } catch (RuntimeException e) { model.addAttribute("error", error(e)); return formulario(model); }
    }

    @PostMapping("/{id}/imagen")
    public String imagen(@PathVariable Long id, @RequestParam MultipartFile foto, RedirectAttributes flash) {
        try { misiones.actualizarImagen(id, foto); flash.addFlashAttribute("mensaje", "Imagen de la misión guardada."); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", error(e)); }
        return "redirect:/admin/misiones";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try { misiones.eliminar(id); flash.addFlashAttribute("mensaje", "Misión eliminada. Se conservaron las insignias obtenidas y el historial."); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", error(e)); }
        return "redirect:/admin/misiones";
    }

    private String formulario(Model model) {
        model.addAttribute("tipos", AdminMisionForm.Tipo.values());
        model.addAttribute("categorias", AdminMisionForm.Categoria.values());
        return "admin/misiones-nueva";
    }

    private String error(RuntimeException e) { return ErroresApi.mensaje(e, "el servicio de incentivos"); }
}
