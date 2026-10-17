package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.services.ImportacionCsvService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Controller
@RequestMapping("/admin/importar-csv")
public class ImportacionCsvController {
    private final ImportacionCsvService servicio;
    public ImportacionCsvController(ImportacionCsvService servicio) { this.servicio = servicio; }
    @GetMapping public String pagina() { return "admin/importar-csv"; }
    @GetMapping("/estado") @ResponseBody
    public ResponseEntity<ImportacionCsvService.Estado> estado() {
        var estado = servicio.estado();
        return estado == null ? ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build() : respuesta(estado);
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseBody
    public ResponseEntity<ImportacionCsvService.Estado> iniciar(@RequestParam("archivo") MultipartFile archivo) { return respuesta(servicio.iniciar(archivo)); }
    @PostMapping("/{id}/continuar") @ResponseBody
    public ResponseEntity<ImportacionCsvService.Estado> continuar(@PathVariable UUID id) { return respuesta(servicio.procesar(id)); }
    @GetMapping("/{id}/credenciales")
    public ResponseEntity<byte[]> credenciales(@PathVariable UUID id) { return descarga(servicio.credenciales(id), "credenciales-donantes.csv"); }
    @GetMapping("/{id}/errores")
    public ResponseEntity<byte[]> errores(@PathVariable UUID id) { return descarga(servicio.errores(id), "errores-importacion.csv"); }
    private ResponseEntity<ImportacionCsvService.Estado> respuesta(ImportacionCsvService.Estado estado) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(estado);
    }
    private ResponseEntity<byte[]> descarga(String csv, String nombre) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8)).body(csv.getBytes(StandardCharsets.UTF_8));
    }
    @ExceptionHandler(IllegalArgumentException.class) @ResponseBody
    public ResponseEntity<java.util.Map<String, String>> invalido(IllegalArgumentException e) {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(java.util.Map.of("error", e.getMessage()));
    }
}
