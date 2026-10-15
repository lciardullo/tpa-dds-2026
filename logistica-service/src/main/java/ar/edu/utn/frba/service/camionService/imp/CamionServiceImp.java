package ar.edu.utn.frba.service.camionService.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.service.camionService.Interface.CamionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionServiceImp implements CamionService {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;

    public CamionServiceImp(CamionRepository camionRepository, RutaRepository rutaRepository) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
    }

    @Override
    public List<CamionResponse> findAll() {
        return camionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CamionResponse findById(Long id) {
        return toResponse(getCamionOrThrow(id));
    }

    @Override
    public CamionResponse create(CamionCreateRequest request) {
        validateCreateRequest(request);
        Camion camion = new Camion(
                request.patente(),
                request.capacidadVolumenM3(),
                request.alturaM(),
                request.capacidadCargaKg()
        );
        return toResponse(camionRepository.save(camion));
    }

    @Override
    public CamionResponse update(CamionUpdateRequest request) {
        validateUpdateRequest(request);
        Camion camion = getCamionOrThrow(request.id());
        camion.setPatente(request.patente());
        camion.setCapacidadVolumenM3(request.capacidadVolumenM3());
        camion.setAlturaM(request.alturaM());
        camion.setCapacidadCargaKg(request.capacidadCargaKg());
        return toResponse(camionRepository.save(camion));
    }

    @Override
    public CamionResponse darDeBaja(Long id) {
        Camion camion = getCamionOrThrow(id);
        if (rutaRepository.existsRutaActivaByCamionId(id)) {
            throw new BusinessException("No se puede dar de baja un camion con una ruta en curso");
        }
        camion.darDeBaja();
        return toResponse(camionRepository.save(camion));
    }

    @Override
    public synchronized CamionResponse vincularGps(Long id, String identificadorGps) {
        Camion camion = getCamionOrThrow(id);
        String identificador = identificadorGps == null || identificadorGps.isBlank()
                ? null : identificadorGps.trim();
        if (identificador != null && camionRepository.findAll().stream().anyMatch(c ->
                !id.equals(c.getId()) && identificador.equals(c.getIdentificadorGps()))) {
            throw new BusinessException("El dispositivo GPS ya esta asociado a otro camion");
        }
        camion.setIdentificadorGps(identificador);
        return toResponse(camionRepository.save(camion));
    }

    @Override
    public void deleteById(Long id) {
        Camion camion = getCamionOrThrow(id);
        if (rutaRepository.existsRutaByCamionId(id)) {
            throw new BusinessException("No se puede eliminar un camion asignado a una ruta");
        }
        camionRepository.delete(camion);
    }

    private Camion getCamionOrThrow(Long id) {
        return camionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro camion con id " + id));
    }

    private CamionResponse toResponse(Camion camion) {
        return new CamionResponse(
                camion.getId(),
                camion.getPatente(),
                camion.getCapacidadVolumenM3(),
                camion.getAlturaM(),
                camion.getCapacidadCargaKg(),
                camion.isActivo(),
                camion.getIdentificadorGps()
        );
    }

    private void validateCreateRequest(CamionCreateRequest request) {
        if (request == null) throw new BusinessException("El body del camion es obligatorio");
        if (request.patente() == null || request.patente().isBlank()) {
            throw new BusinessException("La patente del camion es obligatoria");
        }
        if (request.capacidadVolumenM3() <= 0) {
            throw new BusinessException("La capacidad de volumen del camion debe ser mayor a cero");
        }
        if (request.alturaM() <= 0) {
            throw new BusinessException("La altura del camion debe ser mayor a cero");
        }
        if (request.capacidadCargaKg() <= 0) {
            throw new BusinessException("La capacidad de carga del camion debe ser mayor a cero");
        }
    }

    private void validateUpdateRequest(CamionUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del camion es obligatorio");
        if (request.id() == null) {
            throw new BusinessException("El id del camion es obligatorio");
        }
        if (request.patente() == null || request.patente().isBlank()) {
            throw new BusinessException("La patente del camion es obligatoria");
        }
        if (request.capacidadVolumenM3() <= 0) {
            throw new BusinessException("La capacidad de volumen del camion debe ser mayor a cero");
        }
        if (request.alturaM() <= 0) {
            throw new BusinessException("La altura del camion debe ser mayor a cero");
        }
        if (request.capacidadCargaKg() <= 0) {
            throw new BusinessException("La capacidad de carga del camion debe ser mayor a cero");
        }
    }
}
