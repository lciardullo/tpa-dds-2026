package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.NotificacionesVistaService;
import org.springframework.web.bind.annotation.PostMapping;

import ar.edu.utn.frba.frontend.dto.AdminLogisticaVistas.RutaTarjeta;
import ar.edu.utn.frba.frontend.services.admin.AdminLogisticaService;
import ar.edu.utn.frba.frontend.services.admin.AdminRankingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final int RUTAS_EN_DASHBOARD = 5;

    private final AdminLogisticaService logistica;
    private final AdminRankingService ranking;
    private final NotificacionesVistaService notificaciones;

    public AdminController(AdminLogisticaService logistica, AdminRankingService ranking,
            NotificacionesVistaService notificaciones) {
        this.logistica = logistica;
        this.ranking = ranking;
        this.notificaciones = notificaciones;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<RutaTarjeta> rutas = logistica.rutasDeHoy();
        model.addAttribute("kpis", logistica.kpis());
        model.addAttribute("rutas", rutas.stream().limit(RUTAS_EN_DASHBOARD).toList());
        model.addAttribute("rutasEnTraslado", rutas.stream().filter(r -> "En traslado".equals(r.estado())).count());
        model.addAttribute("actividad", logistica.actividadReciente());
        model.addAttribute("donanteDelMes", ranking.donanteDelMes());
        return "admin/dashboard";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model, @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int pagina) {
        notificaciones.deUsuario("ADMIN", pagina, ar.edu.utn.frba.frontend.dto.Pagina.TAMANIO).mostrar(model, "notificaciones");
        return "admin/notificaciones";
    }

    @PostMapping("/notificaciones/leer-todas")
    public String marcarLeidas() {
        notificaciones.marcarTodasComoLeidas("ADMIN");
        return "redirect:/admin/notificaciones";
    }

}
