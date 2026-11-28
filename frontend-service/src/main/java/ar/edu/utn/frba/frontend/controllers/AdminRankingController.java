package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.admin.AdminRankingService;
import ar.edu.utn.frba.frontend.services.internal.ErroresApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DateTimeException;
import java.time.YearMonth;

@Controller
@RequestMapping("/admin/ranking")
public class AdminRankingController {

    private final AdminRankingService ranking;

    public AdminRankingController(AdminRankingService ranking) {
        this.ranking = ranking;
    }

    @GetMapping
    public String ranking(@RequestParam(required = false) String mes, Model model,
            @RequestParam(defaultValue = "0") int paginaMensual, @RequestParam(defaultValue = "0") int paginaHistorica) {
        YearMonth seleccionado = parsear(mes);
        model.addAttribute("meses", ranking.meses());
        model.addAttribute("mesSeleccionado", seleccionado.toString());
        model.addAttribute("tituloMes", ranking.etiqueta(seleccionado));
        var mensual = ranking.posiciones(seleccionado);
        if (mensual != null) ar.edu.utn.frba.frontend.dto.Pagina.deLista(mensual, paginaMensual)
                .mostrar(model, "posiciones", "paginacionMensual");
        var historico = ranking.posicionesHistoricas();
        if (historico != null) ar.edu.utn.frba.frontend.dto.Pagina.deLista(historico, paginaHistorica)
                .mostrar(model, "posicionesHistoricas", "paginacionHistorica");
        model.addAttribute("historial", ranking.historial());
        return "admin/ranking";
    }

    // El ranking de incentivos-service hay que generarlo antes de poder consultarlo.
    @PostMapping("/generar")
    public String generar(@RequestParam(required = false) String mes, RedirectAttributes flash) {
        YearMonth ym = parsear(mes);
        try {
            ranking.generar(ym);
            flash.addFlashAttribute("mensaje", "Ranking de " + ranking.etiqueta(ym) + " generado.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de incentivos"));
        }
        return "redirect:/admin/ranking?mes=" + ym;
    }

    @PostMapping("/generar-historico")
    public String generarHistorico(@RequestParam(required = false) String mes, RedirectAttributes flash) {
        try {
            ranking.generarHistorico();
            flash.addFlashAttribute("mensaje", "Ranking histórico generado.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de incentivos"));
        }
        return "redirect:/admin/ranking?mes=" + parsear(mes) + "#panel-historico";
    }

    private YearMonth parsear(String mes) {
        if (mes == null || mes.isBlank()) return YearMonth.now();
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeException e) {
            return YearMonth.now();
        }
    }
}
