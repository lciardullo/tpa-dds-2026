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
    private final ar.edu.utn.frba.frontend.services.imagenes.ImagenesService imagenes;
    private final ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas;

    public AdminDonacionesController(AdminDonacionesService donaciones,
            ar.edu.utn.frba.frontend.services.imagenes.ImagenesService imagenes,
            ar.edu.utn.frba.frontend.services.imagenes.FotosEntregasService fotosEntregas) {
        this.donaciones = donaciones;
        this.imagenes = imagenes;
        this.fotosEntregas = fotosEntregas;
    }

    @GetMapping
    public String listar(Model model, @RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "") String estado, @RequestParam(defaultValue = "0") int pagina) {
        model.addAttribute("estados", AdminDonacionesService.ESTADOS);
        model.addAttribute("fotosEntregas", java.util.Map.of());
        try {
            var resultado = donaciones.pagina(null, buscar, estado, null, java.util.List.of(), pagina);
            resultado.mostrar(model, "filas");
            model.addAttribute("fotosEntregas", fotosEntregas.paraSegmentos(resultado.content().stream()
                    .map(ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila::idSegmentada).toList()));
        } catch (RuntimeException e) {
            ar.edu.utn.frba.frontend.dto.Pagina.vacia(pagina).mostrar(model, "filas");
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
    public String asignar(@PathVariable Long id, @RequestParam Long entidadId, @RequestParam Long necesidadId, RedirectAttributes flash) {
        try {
            donaciones.asignar(id, entidadId, necesidadId);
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

    @GetMapping("/buscar-donantes")
    @ResponseBody
    public ResponseEntity<?> buscarDonantes(@RequestParam(defaultValue = "") String consulta) {
        try { return ResponseEntity.ok(donaciones.buscarDonantes(consulta)); }
        catch (RuntimeException e) {
            return ResponseEntity.status(e instanceof IllegalArgumentException ? 400 : 502)
                    .body(java.util.Map.of("mensaje", ErroresApi.mensaje(e, "el servicio de donantes")));
        }
    }

    @PostMapping("/segmentadas/{id}/vencida")
    public String marcarVencida(@PathVariable Long id, RedirectAttributes flash) {
        try {
            donaciones.marcarVencida(id);
            flash.addFlashAttribute("mensaje", "Donación marcada como vencida correctamente.");
        } catch (RuntimeException e) {
            flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes"));
        }
        return "redirect:/admin/donaciones";
    }

    @PostMapping("/nueva")
    public String registrar(HttpServletRequest request, Model model, RedirectAttributes flash) {
        String error = null;
        DonacionNuevaForm form = null;
        try {
            form = donaciones.formDesde(request.getParameterMap());
            var archivos = request instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                    ? multipart.getFiles("foto") : java.util.List.<org.springframework.web.multipart.MultipartFile>of();
            if (!archivos.isEmpty() && archivos.size() != form.bienDescripcion().size())
                throw new IllegalArgumentException("Revisá las fotos: cada bien admite una foto.");
            var fotos = archivos.stream().map(a -> a.isEmpty() ? null : imagenes.guardar(a, true, java.util.Set.of())).toList();
            if (fotos.isEmpty()) donaciones.registrar(form);
            else donaciones.registrar(form, fotos);
        } catch (RuntimeException e) {
            error = ErroresApi.mensaje(e, "el servicio de donantes");
        }
        if (error == null) {
            flash.addFlashAttribute("mensaje", "Donación registrada correctamente.");
            return "redirect:/admin/donaciones";
        }
        model.addAttribute("error", error);
        model.addAttribute("form", form);
        model.addAttribute("donanteSeleccionado", donaciones.donanteSeleccionado(form == null ? null : form.idDonante()));
        cargarOpciones(model);
        return "admin/donaciones-nueva";
    }

    private void cargarOpciones(Model model) {
        model.addAttribute("categorias", donaciones.categorias());
    }

    @PostMapping("/segmentadas/{id}/foto")
    public String actualizarFoto(@PathVariable Long id, @RequestParam org.springframework.web.multipart.MultipartFile foto, RedirectAttributes flash) {
        try {
            donaciones.actualizarFoto(id, imagenes.guardar(foto, true, java.util.Set.of()));
            flash.addFlashAttribute("mensaje", "Foto de la donación guardada.");
        } catch (RuntimeException e) { flash.addFlashAttribute("error", ErroresApi.mensaje(e, "el servicio de donantes")); }
        return "redirect:/admin/donaciones";
    }
}
