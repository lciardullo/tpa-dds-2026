package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.ChoferForm;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/choferes")
public class AdminChoferesController {
    private final LogisticaApiService logistica;

    public AdminChoferesController(LogisticaApiService logistica) { this.logistica = logistica; }

    @GetMapping
    public String listar(Model model, @RequestParam(defaultValue = "") String buscar,
                         @RequestParam(defaultValue = "0") int pagina) {
        try {
            logistica.choferes(buscar, pagina).mostrar(model, "choferes");
        } catch (RuntimeException e) {
            ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina).mostrar(model, "choferes");
            model.addAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "admin/choferes";
    }

    @PostMapping
    public String crear(@RequestParam String nombre, @RequestParam String apellido, @RequestParam String dni,
                        @RequestParam String telefono, RedirectAttributes flash) {
        return ejecutar(flash, "Chofer creado.", () -> logistica.crearChofer(new ChoferForm(nombre, apellido, dni, telefono)));
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam String nombre, @RequestParam String apellido,
                             @RequestParam String dni, @RequestParam String telefono, RedirectAttributes flash) {
        return ejecutar(flash, "Chofer actualizado.", () -> logistica.actualizarChofer(id, new ChoferForm(nombre, apellido, dni, telefono)));
    }

    @PostMapping("/{id}/baja")
    public String baja(@PathVariable Long id, RedirectAttributes flash) {
        return ejecutar(flash, "Chofer dado de baja.", () -> logistica.darDeBajaChofer(id));
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        return ejecutar(flash, "Chofer eliminado.", () -> logistica.eliminarChofer(id));
    }

    private String ejecutar(RedirectAttributes flash, String mensaje, Runnable accion) {
        try { accion.run(); flash.addFlashAttribute("mensaje", mensaje); }
        catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensajeGestion(e, "el servicio de logística")); }
        return "redirect:/admin/choferes";
    }
}
