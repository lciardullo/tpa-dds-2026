package ar.edu.utn.frba.service.rubro;

import ar.edu.utn.frba.domain.donante.Rubro;
import ar.edu.utn.frba.dtos.donante.RubroRequest;
import ar.edu.utn.frba.dtos.donante.RubroResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.RubroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RubroService {
    private final RubroRepository rubroRepository;

    public RubroService(RubroRepository rubroRepository) {
        this.rubroRepository = rubroRepository;
    }

    public RubroResponse create(RubroRequest request) {
        if (request == null || request.nombreRubro() == null || request.nombreRubro().isBlank()) {
            throw new BusinessException("El nombre del rubro es obligatorio");
        }
        return toResponse(rubroRepository.save(new Rubro(request.nombreRubro())));
    }

    public List<RubroResponse> findAll() {
        return rubroRepository.findAll().stream().map(this::toResponse).toList();
    }

    public RubroResponse findById(Long id) {
        return toResponse(rubroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el rubro con id " + id)));
    }

    private RubroResponse toResponse(Rubro rubro) {
        return new RubroResponse(rubro.getId(), rubro.getNombreRubro());
    }
}
