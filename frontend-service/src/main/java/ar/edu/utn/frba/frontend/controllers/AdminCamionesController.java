package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.CamionCreateDTO;
import ar.edu.utn.frba.frontend.dto.CamionUpdateDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/camiones")
public class AdminCamionesController {

    private final AdminLogisticaService vistas;
    private final LogisticaApiService logistica;

    public AdminCamionesController(AdminLogisticaService vistas, LogisticaApiService logistica) {
        this.vistas = vistas;
        this.logistica = logistica;
    }

    @GetMapping
    public String listar(Model model, @RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "") String estado, @RequestParam(defaultValue = "0") int pagina) {
        String texto = buscar.strip().toLowerCase(java.util.Locale.ROOT);
        var camiones = vistas.camiones().stream().filter(c ->
                c.searchText().toLowerCase(java.util.Locale.ROOT).contains(texto)
                        && (estado.isBlank() || estado.equals(c.estado()))).toList();
        ar.edu.utn.frba.frontend.dto.Pagina.deLista(camiones, pagina).mostrar(model, "camiones");
        return "admin/camiones";
    }

    @PostMapping
    public String crear(@RequestParam String patente, @RequestParam int volumen, @RequestParam int altura,
                        @RequestParam int carga, RedirectAttributes flash) {
        return ejecutar(flash, "Camión creado correctamente.", () ->
                logistica.crearCamion(new CamionCreateDTO(patente.trim(), volumen, altura, carga)));
    }

    // HTML solo permite GET y POST: el PUT / DELETE del back se hace desde estos POST.
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam String patente, @RequestParam int volumen,
                             @RequestParam int altura, @RequestParam int carga, RedirectAttributes flash) {
        return ejecutar(flash, "Camión actualizado correctamente.", () ->
                logistica.actualizarCamion(new CamionUpdateDTO(id, patente.trim(), volumen, altura, carga)));
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        return ejecutar(flash, "Camión eliminado correctamente.", () -> logistica.eliminarCamion(id));
    }

    @PostMapping("/{id}/gps")
    public String vincularGps(@PathVariable Long id,
                             @RequestParam(required = false) String identificadorGps,
                             RedirectAttributes flash) {
        return ejecutar(flash, "Dispositivo GPS actualizado.", () -> logistica.vincularGps(id, identificadorGps));
    }

    private String ejecutar(RedirectAttributes flash, String exito, Runnable accion) {
        try {
            accion.run();
            flash.addFlashAttribute("mensaje", exito);
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de logística"));
        }
        return "redirect:/admin/camiones";
    }
}
