package ar.edu.utn.frba.frontend.controllers;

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

    public AdminController(AdminLogisticaService logistica, AdminRankingService ranking) {
        this.logistica = logistica;
        this.ranking = ranking;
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

    // TODO: no hay un endpoint de notificaciones para el rol administración en notificaciones-service
    //  (los avisos se guardan por destinatario), así que la pantalla muestra el estado vacío.
    @GetMapping("/notificaciones")
    public String notificaciones() {
        return "admin/notificaciones";
    }

    // TODO: donantes-service no tiene importación masiva; la pantalla es una simulación de la interfaz.
    @GetMapping("/importar-csv")
    public String importarCsv() {
        return "admin/importar-csv";
    }
}
