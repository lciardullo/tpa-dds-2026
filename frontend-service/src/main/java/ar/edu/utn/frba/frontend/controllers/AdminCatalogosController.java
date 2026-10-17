package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/catalogos")
public class AdminCatalogosController {
    private final DonantesApiService donantes;
    public AdminCatalogosController(DonantesApiService donantes) { this.donantes = donantes; }

    @GetMapping
    public String listar(Model model) {
        try { model.addAttribute("categorias", donantes.obtenerCategorias()); }
        catch (RuntimeException e) {
            model.addAttribute("categorias", java.util.List.of());
            model.addAttribute("errorCategorias", ErroresApi.mensaje(e, "el catálogo de categorías"));
        }
        try { model.addAttribute("rubros", donantes.obtenerRubros()); }
        catch (RuntimeException e) {
            model.addAttribute("rubros", java.util.List.of());
            model.addAttribute("errorRubros", ErroresApi.mensaje(e, "el catálogo de rubros"));
        }
        return "admin/catalogos";
    }

    @PostMapping("/categorias")
    public String categoria(@RequestParam String nombre, @RequestParam(defaultValue = "false") boolean requiereEstado,
                            @RequestParam(defaultValue = "false") boolean requiereFechaVencimiento, RedirectAttributes flash) {
        return ejecutar(flash, () -> donantes.crearCategoria(nombre(nombre), requiereEstado, requiereFechaVencimiento));
    }

    @PostMapping("/categorias/{id}/subcategorias")
    public String subcategoria(@PathVariable Long id, @RequestParam String nombre, RedirectAttributes flash) {
        return ejecutar(flash, () -> donantes.crearSubCategoria(id, nombre(nombre)));
    }

    @PostMapping("/rubros")
    public String rubro(@RequestParam String nombre, RedirectAttributes flash) {
        return ejecutar(flash, () -> donantes.crearRubro(nombre(nombre)));
    }

    private String nombre(String valor) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Ingresá un nombre.");
        return valor.trim();
    }

    private String ejecutar(RedirectAttributes flash, Runnable accion) {
        try { accion.run(); flash.addFlashAttribute("mensaje", "El catálogo se actualizó correctamente."); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de donantes")); }
        return "redirect:/admin/catalogos";
    }
}
