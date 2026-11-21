package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.service.donanteService.imp.ImportacionDonanteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/donantes/importacion")
@PreAuthorize("hasRole('ADMIN')")
public class ImportacionDonanteController {
    private final ImportacionDonanteService servicio;
    public ImportacionDonanteController(ImportacionDonanteService servicio) { this.servicio = servicio; }
    @PostMapping("/lote")
    @FlowLog(event = "donor.import.batch", value = "Lote de donantes importado")
    public java.util.List<ImportacionDonanteService.ResultadoFila> importarLote(@RequestBody java.util.List<ImportacionDonanteService.Fila> filas) {
        try { return servicio.importarLote(filas); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
    @PostMapping
    @FlowLog(event = "donor.import.completed", value = "Importación de donante procesada")
    public ImportacionDonanteService.Resultado importar(@RequestBody ImportacionDonanteService.Fila fila) {
        try { return servicio.importar(fila); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
