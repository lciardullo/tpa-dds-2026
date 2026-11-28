package ar.edu.utn.frba.service.choferService.imp;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.service.choferService.Interface.ChoferService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChoferServiceImp implements ChoferService {

    private final ChoferRepository choferRepository;
    private final RutaRepository rutaRepository;

    public ChoferServiceImp(ChoferRepository choferRepository, RutaRepository rutaRepository) {
        this.choferRepository = choferRepository;
        this.rutaRepository = rutaRepository;
    }

    @Override
    public List<ChoferResponse> findAll() {
        return choferRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public PaginaChoferes buscar(String buscar, int pagina, int tamanio) {
        int numero = Math.max(0, pagina);
        int limite = Math.clamp(tamanio, 1, 100);
        int inicio = (int) Math.min(Integer.MAX_VALUE, (long) numero * limite);
        var filas = choferRepository.buscar(buscar, inicio, limite);
        int totalPaginas = (int) Math.min(Integer.MAX_VALUE, Math.ceilDiv(choferRepository.contar(buscar), limite));
        return new PaginaChoferes(filas.stream().map(this::toResponse).toList(),
                numero, (long) numero + 1 >= totalPaginas, totalPaginas);
    }

    @Override
    public ChoferResponse findById(Long id) {
        return toResponse(getChoferOrThrow(id));
    }

    @Override
    public ChoferResponse create(ChoferCreateRequest request) {
        validateCreateRequest(request);
        Chofer chofer = new Chofer(
                request.nombre(),
                request.apellido(),
                request.dni(),
                request.telefono()
        );
        return toResponse(choferRepository.save(chofer));
    }

    @Override
    public ChoferResponse update(ChoferUpdateRequest request) {
        validateUpdateRequest(request);
        Chofer chofer = getChoferOrThrow(request.id());
        chofer.setNombre(request.nombre());
        chofer.setApellido(request.apellido());
        chofer.setDni(request.dni());
        chofer.setTelefono(request.telefono());
        return toResponse(choferRepository.save(chofer));
    }

    @Override
    public ChoferResponse darDeBaja(Long id) {
        Chofer chofer = getChoferOrThrow(id);
        if (rutaRepository.existsRutaActivaByChoferId(id)) {
            throw new BusinessException("No se puede dar de baja un chofer con una ruta en curso");
        }
        chofer.darDeBaja();
        return toResponse(choferRepository.save(chofer));
    }

    @Override
    public void deleteById(Long id) {
        Chofer chofer = getChoferOrThrow(id);
        if (rutaRepository.existsRutaByChoferId(id)) {
            throw new BusinessException("No se puede eliminar un chofer asignado a una ruta");
        }
        choferRepository.delete(chofer);
    }

    private Chofer getChoferOrThrow(Long id) {
        return choferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro chofer con id " + id));
    }

    private ChoferResponse toResponse(Chofer chofer) {
        return new ChoferResponse(
                chofer.getId(),
                chofer.getNombre(),
                chofer.getApellido(),
                chofer.getDni(),
                chofer.getTelefono(),
                chofer.isActivo()
        );
    }

    private void validateCreateRequest(ChoferCreateRequest request) {
        if (request == null) throw new BusinessException("El body del chofer es obligatorio");
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new BusinessException("El nombre del chofer es obligatorio");
        }
        if (request.apellido() == null || request.apellido().isBlank()) {
            throw new BusinessException("El apellido del chofer es obligatorio");
        }
        if (request.dni() == null || request.dni().isBlank()) {
            throw new BusinessException("El dni del chofer es obligatorio");
        }
        if (request.telefono() == null || request.telefono().isBlank()) {
            throw new BusinessException("El telefono del chofer es obligatorio");
        }
    }

    private void validateUpdateRequest(ChoferUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del chofer es obligatorio");
        if (request.id() == null) {
            throw new BusinessException("El id del chofer es obligatorio");
        }
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new BusinessException("El nombre del chofer es obligatorio");
        }
        if (request.apellido() == null || request.apellido().isBlank()) {
            throw new BusinessException("El apellido del chofer es obligatorio");
        }
        if (request.dni() == null || request.dni().isBlank()) {
            throw new BusinessException("El dni del chofer es obligatorio");
        }
        if (request.telefono() == null || request.telefono().isBlank()) {
            throw new BusinessException("El telefono del chofer es obligatorio");
        }
    }
}
