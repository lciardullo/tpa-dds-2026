package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.categoria.*;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }

    @GetMapping public List<CategoriaResponse> getAll() { return service.findAll(); }
    @GetMapping("/{id}") public CategoriaResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@RequestBody CategoriaCreateRequest request) {
        return service.create(request);
    }
    @PostMapping("/{id}/subcategorias") @ResponseStatus(HttpStatus.CREATED)
    public SubCategoriaResponse addSubCategoria(@PathVariable Long id,
                                                 @RequestBody SubCategoriaCreateRequest request) {
        return service.addSubCategoria(id, request);
    }
}
