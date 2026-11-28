package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.categoria.*;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }

    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    @GetMapping public List<CategoriaResponse> getAll() { return service.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE', 'ENTIDAD', 'ENTIDAD_BENEFICIARIA')")
    public CategoriaResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE') or hasAuthority('CREAR_CATEGORIA')")
    @FlowLog(event = "category.created", value = "Categoría creada")
    public CategoriaResponse create(@RequestBody CategoriaCreateRequest request) {
        return service.create(request);
    }

    @PostMapping("/{id}/subcategorias")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE') or hasAuthority('CREAR_SUBCATEGORIA')")
    @FlowLog(event = "subcategory.created", value = "Subcategoría creada")
    public SubCategoriaResponse addSubCategoria(@PathVariable Long id,
                                                 @RequestBody SubCategoriaCreateRequest request) {
        return service.addSubCategoria(id, request);
    }
}
