package ar.edu.utn.frba.service.categoria;

import ar.edu.utn.frba.domain.categoria.*;
import ar.edu.utn.frba.dtos.categoria.*;
import ar.edu.utn.frba.dtos.donacion.SubCategoriaResponse;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.mappers.CategoriaDtoMapper;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository repository;
    public CategoriaService(CategoriaRepository repository) { this.repository = repository; }
    public List<CategoriaResponse> findAll() {
        return repository.findAll().stream().map(CategoriaDtoMapper::toResponse).toList();
    }
    public CategoriaResponse findById(Long id) { return CategoriaDtoMapper.toResponse(getCategoria(id)); }
    public CategoriaResponse create(CategoriaCreateRequest request) {
        if (request == null) throw new BusinessException("El body de la categoria es obligatorio");
        if (repository.findAll().stream().anyMatch(c -> c.getNombre().equalsIgnoreCase(request.nombre())))
            throw new BusinessException("Ya existe una categoria con ese nombre");
        return CategoriaDtoMapper.toResponse(repository.save(new Categoria(request.nombre(),
                request.requiereEstado(), request.requiereFechaVencimiento())));
    }
    public SubCategoriaResponse addSubCategoria(Long categoriaId, SubCategoriaCreateRequest request) {
        if (request == null) throw new BusinessException("El body de la subcategoria es obligatorio");
        return CategoriaDtoMapper.toResponse(repository.save(getCategoria(categoriaId)
                .agregarSubCategoria(request.nombre())));
    }
    public SubCategoria getSubCategoria(Long id) {
        return repository.findSubCategoriaById(id).orElseThrow(() ->
                new ResourceNotFoundException("No se encontro la subcategoria con id " + id));
    }
    private Categoria getCategoria(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("No se encontro la categoria con id " + id));
    }
}
