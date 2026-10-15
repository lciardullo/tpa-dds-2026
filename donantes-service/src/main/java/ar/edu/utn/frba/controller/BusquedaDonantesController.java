package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.service.donanteService.imp.BusquedaDonantesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/donantes/busqueda")
@PreAuthorize("hasRole('ADMIN')")
public class BusquedaDonantesController {
    private final BusquedaDonantesService busqueda;
    public BusquedaDonantesController(BusquedaDonantesService busqueda) { this.busqueda = busqueda; }

    @GetMapping
    public List<BusquedaDonantesService.Opcion> buscar(@RequestParam(defaultValue = "") String consulta) {
        try { return busqueda.buscar(consulta); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }

    @GetMapping("/{id}")
    public BusquedaDonantesService.Opcion porId(@PathVariable UUID id) {
        return busqueda.porId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donante inexistente"));
    }
}
