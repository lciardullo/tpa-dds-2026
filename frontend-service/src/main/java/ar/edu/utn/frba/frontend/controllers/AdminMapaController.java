package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.admin.AdminMapaService;
import ar.edu.utn.frba.frontend.services.admin.AdminMapaService.MapaDatos;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminMapaController {

    private final AdminMapaService mapa;

    public AdminMapaController(AdminMapaService mapa) {
        this.mapa = mapa;
    }

    @GetMapping("/admin/mapa")
    public String mapa(Model model) {
        MapaDatos datos = mapa.datos();
        model.addAttribute("camiones", datos.camiones());
        model.addAttribute("cantidadEntregas", datos.entregas().size());
        model.addAttribute("mapaJson", mapa.aJson(datos));
        return "admin/mapa";
    }

    @GetMapping("/admin/mapa/ubicaciones")
    @org.springframework.web.bind.annotation.ResponseBody
    public org.springframework.http.ResponseEntity<java.util.List<AdminMapaService.CamionPin>> ubicaciones() {
        return org.springframework.http.ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore()).body(mapa.camionesActualizados());
    }
}
