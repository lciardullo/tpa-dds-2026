package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.IncentivosApiService;
import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Set;

@Controller
@RequestMapping("/admin/insignias")
public class AdminInsigniasController {
    private final IncentivosApiService incentivos;
    private final ImagenesService imagenes;
    public AdminInsigniasController(IncentivosApiService incentivos, ImagenesService imagenes) { this.incentivos = incentivos; this.imagenes = imagenes; }
    @GetMapping public String listar(Model model, @RequestParam(defaultValue = "0") int pagina) {
        try { ar.edu.utn.frba.frontend.dto.Pagina.deLista(incentivos.catalogoInsignias(), pagina).mostrar(model, "insignias"); }
        catch (RuntimeException e) { model.addAttribute("insignias", java.util.List.of()); model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de incentivos")); }
        return "admin/insignias";
    }
    @PostMapping("/{id}/imagen") public String guardar(@PathVariable Long id, @RequestParam MultipartFile foto, RedirectAttributes flash) {
        try { incentivos.actualizarImagenInsignia(id, imagenes.guardar(foto, true, Set.of())); flash.addFlashAttribute("mensaje", "Imagen de la insignia guardada."); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de incentivos")); }
        return "redirect:/admin/insignias";
    }
}
