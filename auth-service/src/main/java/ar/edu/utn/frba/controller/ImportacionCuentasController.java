package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.ImportacionCuentasService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth/donantes/importacion")
@PreAuthorize("hasRole('ADMIN')")
public class ImportacionCuentasController {
    private final ImportacionCuentasService servicio;
    public ImportacionCuentasController(ImportacionCuentasService servicio) { this.servicio = servicio; }
    @PostMapping("/validar-lote") public Map<String, String> validar(@RequestBody List<String> emails) { return servicio.validar(emails); }
    @PostMapping("/lote") public List<ImportacionCuentasService.Resultado> importar(@RequestBody List<AltaDonanteController.Solicitud> filas) { return servicio.importar(filas); }
}
